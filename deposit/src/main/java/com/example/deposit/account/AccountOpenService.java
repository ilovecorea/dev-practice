package com.example.deposit.account;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

/** 계좌 개설 거래. 상품 확인, 고객확인, 계좌번호 채번, 원장 등록을 한 트랜잭션으로 처리한다. */
public class AccountOpenService {

    /** 고객확인을 다시 할 주기(실습 값). 실제 주기는 금융회사가 고객의 위험도에 따라 정한다. */
    static final int CDD_CYCLE_YEARS = 3;

    private final DataSource dataSource;
    private final RealNameCrypto crypto;

    public AccountOpenService(DataSource dataSource, RealNameCrypto crypto) {
        this.dataSource = dataSource;
        this.crypto = crypto;
    }

    public OpenAccountResult open(OpenAccountRequest req, LocalDate bizDate) {
        validateRealName(req.realNameType(), req.realNameNo());

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Product product = findProduct(conn, req.productCode());
                LocalDate maturity = maturityDate(product, req.termMonths(), bizDate);

                byte[] mac = crypto.mac(req.realNameNo());
                Long customerNo = findCustomer(conn, req.realNameType(), mac, bizDate, req);
                boolean newCustomer = customerNo == null;
                if (newCustomer) {
                    customerNo = insertCustomer(conn, req, mac, bizDate);
                }

                String accountNo = AccountNumber.create(product.code(), nextValue(conn, "account_seq"));
                insertAccount(conn, accountNo, customerNo, product.code(), bizDate, maturity);

                conn.commit();
                return new OpenAccountResult(accountNo, customerNo, newCustomer, bizDate, maturity);
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("계좌 개설 중 DB 오류", e);
        }
    }

    /** 실명번호 구분별 형식: 01 주민등록번호, 02 외국인등록번호, 03 여권번호, 04 사업자등록번호 */
    static void validateRealName(String type, String no) {
        String pattern = switch (type) {
            case "01", "02" -> "\\d{13}";
            case "03" -> "[A-Z0-9]{8,9}";
            case "04" -> "\\d{10}";
            default -> throw new DepositException("E101", "실명번호 구분이 올바르지 않습니다: " + type);
        };
        if (no == null || !no.matches(pattern)) {
            throw new DepositException("E102", "실명번호 형식이 올바르지 않습니다");
        }
    }

    private record Product(String code, String type, Integer minTerm, Integer maxTerm) {
    }

    private Product findProduct(Connection conn, String code) throws SQLException {
        String sql = """
                SELECT product_code, deposit_type, min_term_month, max_term_month
                  FROM product
                 WHERE product_code = ? AND sale_yn = 'Y'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E201", "판매 중인 상품이 아닙니다: " + code);
                }
                return new Product(rs.getString(1), rs.getString(2),
                        rs.getObject(3, Integer.class), rs.getObject(4, Integer.class));
            }
        }
    }

    private static LocalDate maturityDate(Product product, Integer termMonths, LocalDate bizDate) {
        if (product.type().equals("D")) {
            if (termMonths != null) {
                throw new DepositException("E202", "입출금이 자유로운 예금에는 계약기간이 없습니다");
            }
            return null;
        }
        if (termMonths == null || termMonths < product.minTerm() || termMonths > product.maxTerm()) {
            throw new DepositException("E203", "계약기간은 " + product.minTerm() + "~" + product.maxTerm()
                    + "개월이어야 합니다: " + termMonths);
        }
        return bizDate.plusMonths(termMonths);
    }

    /** 고객이 있으면 고객번호를, 없으면 null을 돌려준다. 고객확인 기한이 되었으면 다시 확인한다. */
    private Long findCustomer(Connection conn, String type, byte[] mac, LocalDate bizDate,
                              OpenAccountRequest req) throws SQLException {
        String sql = """
                SELECT customer_no, cdd_due_date
                  FROM customer
                 WHERE real_name_type = ? AND real_name_mac = ?
                   FOR UPDATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setBytes(2, mac);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    requireCddInfo(req);
                    return null;
                }
                long customerNo = rs.getLong(1);
                LocalDate due = rs.getDate(2).toLocalDate();
                if (!bizDate.isBefore(due)) {
                    if (req.address() == null || req.phone() == null) {
                        throw new DepositException("E302", "고객확인 기한이 지났습니다. 주소와 전화번호를 다시 확인해야 합니다");
                    }
                    updateCdd(conn, customerNo, req, bizDate);
                }
                return customerNo;
            }
        }
    }

    private static void requireCddInfo(OpenAccountRequest req) {
        if (req.address() == null || req.phone() == null) {
            throw new DepositException("E301", "고객확인 정보(주소, 전화번호)가 없어 계좌를 개설할 수 없습니다");
        }
    }

    private long insertCustomer(Connection conn, OpenAccountRequest req, byte[] mac, LocalDate bizDate)
            throws SQLException {
        long customerNo = nextValue(conn, "customer_seq");
        String sql = """
                INSERT INTO customer (customer_no, customer_name, real_name_type, real_name_enc, real_name_mac,
                                      address, phone, email, cdd_date, cdd_due_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerNo);
            ps.setString(2, req.customerName());
            ps.setString(3, req.realNameType());
            ps.setBytes(4, crypto.encrypt(req.realNameNo()));
            ps.setBytes(5, mac);
            ps.setString(6, req.address());
            ps.setString(7, req.phone());
            ps.setString(8, req.email());
            ps.setDate(9, Date.valueOf(bizDate));
            ps.setDate(10, Date.valueOf(bizDate.plusYears(CDD_CYCLE_YEARS)));
            ps.executeUpdate();
        }
        return customerNo;
    }

    private void updateCdd(Connection conn, long customerNo, OpenAccountRequest req, LocalDate bizDate)
            throws SQLException {
        String sql = """
                UPDATE customer
                   SET address = ?, phone = ?, email = ?, cdd_date = ?, cdd_due_date = ?
                 WHERE customer_no = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.address());
            ps.setString(2, req.phone());
            ps.setString(3, req.email());
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setDate(5, Date.valueOf(bizDate.plusYears(CDD_CYCLE_YEARS)));
            ps.setLong(6, customerNo);
            ps.executeUpdate();
        }
    }

    private static void insertAccount(Connection conn, String accountNo, long customerNo, String productCode,
                                      LocalDate openDate, LocalDate maturity) throws SQLException {
        String sql = """
                INSERT INTO account (account_no, customer_no, product_code, open_date, maturity_date)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            ps.setLong(2, customerNo);
            ps.setString(3, productCode);
            ps.setDate(4, Date.valueOf(openDate));
            ps.setDate(5, maturity == null ? null : Date.valueOf(maturity));
            ps.executeUpdate();
        }
    }

    private static long nextValue(Connection conn, String sequence) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT " + sequence + ".NEXTVAL FROM DUAL");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
