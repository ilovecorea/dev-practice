package egovframework.example.article.web;

import java.util.List;

import org.egovframe.rte.fdl.property.EgovPropertyService;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.example.article.service.EgovArticleService;
import egovframework.example.article.service.ArticleVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class EgovArticleController {

	@Resource(name = "articleService")
	private EgovArticleService articleService;

	@Resource(name = "propertiesService")
	private EgovPropertyService propertiesService;


	@GetMapping("/egovArticleList.do")
	public String selectArticleList(@ModelAttribute("articleVO") ArticleVO articleVO, ModelMap model) throws Exception {

		articleVO.setPageUnit(propertiesService.getInt("pageUnit"));
		articleVO.setPageSize(propertiesService.getInt("pageSize"));

		PaginationInfo paginationInfo = new PaginationInfo();
		paginationInfo.setCurrentPageNo(articleVO.getPageIndex());
		paginationInfo.setRecordCountPerPage(articleVO.getPageUnit());
		paginationInfo.setPageSize(articleVO.getPageSize());

		articleVO.setFirstIndex(paginationInfo.getFirstRecordIndex());
		articleVO.setLastIndex(paginationInfo.getLastRecordIndex());
		articleVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

		List<?> articleList = articleService.selectArticleList(articleVO);
		model.addAttribute("resultList", articleList);

		int totCnt = articleService.selectArticleListTotCnt(articleVO);
		paginationInfo.setTotalRecordCount(totCnt);

		model.addAttribute("paginationInfo", paginationInfo);

		return "article/egovArticleList";
	}

	/**
	 * Register 화면이 보여지는 모든 핸들러에 FK lookup 콤보 리스트를 모델에 주입한다.
	 * 부모 엔티티당 1회만 조회되며 (uniqueFkParents 로 dedupe 됨), 결과는
	 * `{parentEntityLower}List` 모델 속성으로 노출된다.
	 */
	private void populateArticleReferenceLists(Model model) {
		model.addAttribute("boardList", articleService.selectBoardComboList());
	}

	@PostMapping("/addArticleView.do")
	public String addArticleView(@ModelAttribute("articleVO") ArticleVO articleVO, Model model) throws Exception {
		model.addAttribute("articleVO", articleVO);
		populateArticleReferenceLists(model);
		return "article/egovArticleRegister";
	}

	@PostMapping("/addArticle.do")
	public String addArticle(@Valid @ModelAttribute("articleVO") ArticleVO articleVO, BindingResult bindingResult, Model model, SessionStatus status) throws Exception {
		if (bindingResult.hasErrors()) {
			model.addAttribute("articleVO", articleVO);
			populateArticleReferenceLists(model);
			return "article/egovArticleRegister";
		}
		articleService.insertArticle(articleVO);
		status.setComplete();
		return "redirect:/egovArticleList.do";
	}

	@PostMapping("/updateArticleView.do")
	public String updateArticleView(@ModelAttribute("articleVO") ArticleVO articleVO, Model model) throws Exception {
		ArticleVO detail = articleService.selectArticle(articleVO);
		detail.setSearchCondition(articleVO.getSearchCondition());
		detail.setSearchKeyword(articleVO.getSearchKeyword());
		detail.setPageIndex(articleVO.getPageIndex());
		model.addAttribute("articleVO", detail);
		populateArticleReferenceLists(model);
		return "article/egovArticleRegister";
	}

	@PostMapping("/updateArticle.do")
	public String updateArticle(@Valid @ModelAttribute("articleVO") ArticleVO articleVO, BindingResult bindingResult,
			Model model, RedirectAttributes redirectAttributes, SessionStatus status) throws Exception {
		if (bindingResult.hasErrors()) {
			model.addAttribute("articleVO", articleVO);
			populateArticleReferenceLists(model);
			return "article/egovArticleRegister";
		}
		articleService.updateArticle(articleVO);
		status.setComplete();
		redirectAttributes.addAttribute("searchCondition", articleVO.getSearchCondition());
		redirectAttributes.addAttribute("searchKeyword", articleVO.getSearchKeyword());
		redirectAttributes.addAttribute("pageIndex", articleVO.getPageIndex());
		return "redirect:/egovArticleList.do";
	}

	@PostMapping("/deleteArticle.do")
	public String deleteArticle(@ModelAttribute("articleVO") ArticleVO articleVO, RedirectAttributes redirectAttributes, SessionStatus status) throws Exception {
		articleService.deleteArticle(articleVO);
		status.setComplete();
		redirectAttributes.addAttribute("searchCondition", articleVO.getSearchCondition());
		redirectAttributes.addAttribute("searchKeyword", articleVO.getSearchKeyword());
		redirectAttributes.addAttribute("pageIndex", articleVO.getPageIndex());
		return "redirect:/egovArticleList.do";
	}

}
