package egovframework.example.article.service.impl;

import java.util.List;

import egovframework.example.cmm.vo.FkComboVO;

import org.egovframe.rte.psl.dataaccess.mapper.EgovMapper;

import egovframework.example.article.service.ArticleVO;

@EgovMapper("articleMapper")
public interface ArticleMapper {

	void insertArticle(ArticleVO vo) throws Exception;

	void updateArticle(ArticleVO vo) throws Exception;

	void deleteArticle(ArticleVO vo) throws Exception;

	ArticleVO selectArticle(ArticleVO vo) throws Exception;

	List<?> selectArticleList(ArticleVO vo) throws Exception;

	int selectArticleListTotCnt(ArticleVO vo);

	/** FK lookup: 부모 Board 의 콤보 리스트 (value=PK, label=표시컬럼) */
	List<FkComboVO> selectBoardComboList();

}
