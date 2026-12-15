package com.example.fw;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

/** 업무 코드가 쓰는 공통 DAO. MyBatis SqlSessionTemplate 을 감싼다. 메서드는 전환 전과 같다. */
@Repository("commonDao")
public class CommonDao {

    private final SqlSessionTemplate sqlSession;

    public CommonDao(SqlSessionTemplate sqlSession) {
        this.sqlSession = sqlSession;
    }

    public Object select(String id, Object param) {
        try {
            return sqlSession.selectOne(id, param);
        } catch (DataAccessException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMostSpecificCause().getMessage());
        }
    }

    public int update(String id, Object param) {
        try {
            return sqlSession.update(id, param);
        } catch (DataAccessException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMostSpecificCause().getMessage());
        }
    }

    public void insert(String id, Object param) {
        try {
            sqlSession.insert(id, param);
        } catch (DataAccessException e) {
            throw new BizException("E9999", "DB 오류: " + e.getMostSpecificCause().getMessage());
        }
    }
}
