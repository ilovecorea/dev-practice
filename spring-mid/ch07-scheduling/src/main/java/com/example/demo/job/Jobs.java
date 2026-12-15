package com.example.demo.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 스케줄링 실습의 작업 모음. 작업마다 프로필을 나눠, 실행할 때 고른 프로필의 작업만 예약한다.
//   java -jar <jar> --spring.main.web-application-type=none --spring.profiles.active=rate
// 원고는 rate, delay 작업을 먼저 보여 주고 나머지 작업을 절마다 이 클래스에 추가했다. 여기에는 모두 넣었다.
public class Jobs {

	static final Logger log = LoggerFactory.getLogger(Jobs.class);

	static void work(long millis) {
		try {
			Thread.sleep(millis);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	// fixedRate: 이전 실행의 시작 시각부터 2초마다 시작한다.
	@Component
	@Profile("rate")
	static class RateJob {
		@Scheduled(fixedRate = 2000)
		void run() {
			log.info("fixedRate 시작");
			work(1500);
		}
	}

	// fixedDelay: 이전 실행이 끝난 시각부터 2초 뒤에 시작한다.
	@Component
	@Profile("delay")
	static class DelayJob {
		@Scheduled(fixedDelay = 2000)
		void run() {
			log.info("fixedDelay 시작");
			work(1500);
		}
	}

	// 주기(1초)보다 작업(2.5초)이 길면 다음 실행은 겹치지 않고 이전 작업이 끝나자마자 시작한다.
	@Component
	@Profile("overrun")
	static class OverrunJob {
		@Scheduled(fixedRate = 1000)
		void run() {
			log.info("overrun 시작");
			work(2500);
			log.info("overrun 끝");
		}
	}

	// 초, 분, 시, 일, 월, 요일의 여섯 필드. 5초마다 서울 시간 기준으로 실행한다.
	@Component
	@Profile("cron")
	static class CronJob {
		@Scheduled(cron = "*/5 * * * * *", zone = "Asia/Seoul")
		void run() {
			log.info("cron 실행");
		}
	}

	// 스케줄러 스레드가 하나(기본값)면 report 가 실행되는 4초 동안 heartbeat 가 밀린다.
	// spring.task.scheduling.pool.size 를 늘리면 두 작업이 다른 스레드에서 실행된다.
	@Component
	@Profile("block")
	static class BlockJobs {
		@Scheduled(fixedRate = 1000)
		void heartbeat() {
			log.info("heartbeat");
		}

		@Scheduled(fixedDelay = 10000, initialDelay = 2500)
		void report() {
			log.info("report 시작");
			work(4000);
			log.info("report 끝");
		}
	}

	// 홀수 번째 실행마다 예외를 던진다. 스케줄러는 예외를 ERROR 로그로 남기고 다음 주기에 다시 실행한다.
	@Component
	@Profile("fail")
	static class FailJob {
		private int count;

		@Scheduled(fixedRate = 1000)
		void run() {
			count++;
			log.info("fail 실행 {}회", count);
			if (count % 2 == 1) {
				throw new IllegalStateException("집계 실패 " + count);
			}
		}
	}
}
