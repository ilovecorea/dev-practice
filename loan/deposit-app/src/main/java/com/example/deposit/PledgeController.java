package com.example.deposit;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 질권 해제 API. 질권 설정은 계좌 아래(/accounts/{accountNo}/pledges)에서 한다. */
@RestController
@RequestMapping("/pledges")
public class PledgeController {

    public record ReleaseRequest(String loanNo) {
    }

    private final PledgeService pledges;

    public PledgeController(PledgeService pledges) {
        this.pledges = pledges;
    }

    @PostMapping("/{pledgeId}/release")
    public Pledge release(@PathVariable long pledgeId, @RequestBody ReleaseRequest req) {
        return pledges.release(pledgeId, req.loanNo());
    }
}
