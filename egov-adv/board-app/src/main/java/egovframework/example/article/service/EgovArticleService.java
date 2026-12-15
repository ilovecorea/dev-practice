package egovframework.example.article.service;

import java.util.List;

import egovframework.example.cmm.vo.FkComboVO;

public interface EgovArticleService {

	void insertArticle(ArticleVO vo) throws Exception;

	void updateArticle(ArticleVO vo) throws Exception;

	void deleteArticle(ArticleVO vo) throws Exception;

	ArticleVO selectArticle(ArticleVO vo) throws Exception;

	List<?> selectArticleList(ArticleVO vo) throws Exception;

	int selectArticleListTotCnt(ArticleVO vo);

	/** FK lookup: 부모 Board 의 콤보 리스트 (Register 화면 select 옵션 소스) */
	List<FkComboVO> selectBoardComboList();

}
