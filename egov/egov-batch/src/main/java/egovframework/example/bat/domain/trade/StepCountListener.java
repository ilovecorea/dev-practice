package egovframework.example.bat.domain.trade;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

/**
 * 9편: 스텝이 끝난 뒤 읽은 건수, 걸러진 건수, 기록한 건수, 커밋 횟수를 로그로 남긴다.
 */
public class StepCountListener implements StepExecutionListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(StepCountListener.class);

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        LOGGER.info("step={}, read={}, filter={}, write={}, commit={}",
                stepExecution.getStepName(), stepExecution.getReadCount(), stepExecution.getFilterCount(),
                stepExecution.getWriteCount(), stepExecution.getCommitCount());
        return stepExecution.getExitStatus();
    }
}
