-- 언두 설정을 원래대로 돌리고, 실습용 언두 테이블스페이스를 지운다.
alter session set container = ORCLPDB1;
alter system set undo_tablespace = UNDOTBS1;
drop tablespace undo_small including contents and datafiles;
update bank.txn set memo = '실습 거래 ' || txn_id where memo like '변경 %';
commit;
