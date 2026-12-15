package com.example.fw;

import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import javax.sql.DataSource;

import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import com.ibatis.common.resources.Resources;
import com.ibatis.sqlmap.client.SqlMapClient;
import com.ibatis.sqlmap.client.SqlMapClientBuilder;
import com.ibatis.sqlmap.client.SqlMapSession;

/** 업무 코드가 쓰는 공통 DAO. iBATIS SqlMapClient 를 감싼다. */
@Repository("commonDao")
public class CommonDao {

    @Resource(name = "dataSource")
    private DataSource dataSource;

    private SqlMapClient sqlMapClient;

    @PostConstruct
    public void init() throws IOException {
        Reader reader = Resources.getResourceAsReader("sqlmap/sql-map-config.xml");
        sqlMapClient = SqlMapClientBuilder.buildSqlMapClient(reader);
        reader.close();
    }

    public Object select(String id, Object param) {
        Connection con = DataSourceUtils.getConnection(dataSource);
        SqlMapSession session = sqlMapClient.openSession(con);
        try {
            return session.queryForObject(id, param);
        } catch (SQLException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMessage());
        } finally {
            session.close();
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }

    public int update(String id, Object param) {
        Connection con = DataSourceUtils.getConnection(dataSource);
        SqlMapSession session = sqlMapClient.openSession(con);
        try {
            return session.update(id, param);
        } catch (SQLException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMessage());
        } finally {
            session.close();
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }

    public void insert(String id, Object param) {
        Connection con = DataSourceUtils.getConnection(dataSource);
        SqlMapSession session = sqlMapClient.openSession(con);
        try {
            session.insert(id, param);
        } catch (SQLException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMessage());
        } finally {
            session.close();
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }
}
