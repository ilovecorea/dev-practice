-- 로컬 언두 모드인지와, 컨테이너마다 있는 언두 테이블스페이스를 확인한다.
select property_value from database_properties where property_name = 'LOCAL_UNDO_ENABLED';
select con_id, tablespace_name from cdb_tablespaces where contents = 'UNDO' order by con_id;
