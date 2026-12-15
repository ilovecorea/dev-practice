package egovframework.example.article.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import egovframework.example.cmm.vo.FkComboVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import egovframework.example.article.service.EgovArticleService;
import egovframework.example.article.service.ArticleVO;
import jakarta.annotation.Resource;

@Service("articleService")
public class EgovArticleServiceImpl extends EgovAbstractServiceImpl implements EgovArticleService {

	private static final Logger LOGGER = LoggerFactory.getLogger(EgovArticleServiceImpl.class);

	@Resource(name = "articleMapper")
	private ArticleMapper articleMapper;

	@Resource(name = "egovArticleIdGnrService")
	private EgovIdGnrService egovArticleIdGnrService;

	@Override
	public void insertArticle(ArticleVO vo) throws Exception {
		// PII 노출 방지: VO 전체(vo.toString()) 가 아니라 생성된 PK 만 로깅.
		// parameterized form 을 사용해 DEBUG 비활성 시 문자열 조립 비용도 회피.
		String id = egovArticleIdGnrService.getNextStringId();
		vo.setArticleId(id);
		LOGGER.debug("insertArticle: articleId={}", id);
		articleMapper.insertArticle(vo);
	}

	@Override
	public void updateArticle(ArticleVO vo) throws Exception {
		articleMapper.updateArticle(vo);
	}

	@Override
	public void deleteArticle(ArticleVO vo) throws Exception {
		articleMapper.deleteArticle(vo);
	}

	@Override
	public ArticleVO selectArticle(ArticleVO vo) throws Exception {
		ArticleVO resultVO = articleMapper.selectArticle(vo);
		if (resultVO == null)
			throw processException("info.nodata.msg");
		return resultVO;
	}

	@Override
	public List<?> selectArticleList(ArticleVO vo) throws Exception {
		return articleMapper.selectArticleList(vo);
	}

	@Override
	public int selectArticleListTotCnt(ArticleVO vo) {
		return articleMapper.selectArticleListTotCnt(vo);
	}

	@Override
	public List<FkComboVO> selectBoardComboList() {
		return articleMapper.selectBoardComboList();
	}

}
