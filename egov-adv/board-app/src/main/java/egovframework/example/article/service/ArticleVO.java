package egovframework.example.article.service;

import org.egovframe.rte.ptl.reactive.validation.EgovNullCheck;

public class ArticleVO extends ArticleDefaultVO {

	private static final long serialVersionUID = 1L;

	private String articleId;
	private String boardId;
	@EgovNullCheck(message="{confirm.required.article.subject}")
	private String subject;

	public String getArticleId() {
		return articleId;
	}

	public void setArticleId(String articleId) {
		this.articleId = articleId;
	}

	public String getBoardId() {
		return boardId;
	}

	public void setBoardId(String boardId) {
		this.boardId = boardId;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

}
