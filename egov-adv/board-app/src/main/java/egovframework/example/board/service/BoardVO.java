package egovframework.example.board.service;

import java.sql.Timestamp;
import org.springframework.format.annotation.DateTimeFormat;
import org.egovframe.rte.ptl.reactive.validation.EgovNullCheck;

public class BoardVO extends BoardDefaultVO {

	private static final long serialVersionUID = 1L;

	private String boardId;
	@EgovNullCheck(message="{confirm.required.board.title}")
	private String title;
	private String content;
	private String writer;
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Timestamp createdAt;

	public String getBoardId() {
		return boardId;
	}

	public void setBoardId(String boardId) {
		this.boardId = boardId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getWriter() {
		return writer;
	}

	public void setWriter(String writer) {
		this.writer = writer;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

}
