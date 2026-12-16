-- 운영 대상 객체가 정리 대상 객체(OPS_OBJECT 목록에 없는 객체)를 참조하는지 찾는다. TOBE로 접속해 실행한다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN name            FORMAT A20
COLUMN type            FORMAT A10
COLUMN referenced_name FORMAT A20
COLUMN referenced_type FORMAT A10
SELECT d.name, d.type, d.referenced_name, d.referenced_type
  FROM user_dependencies d
  JOIN ops_object o ON o.object_name = d.name AND o.object_type = d.type
 WHERE d.referenced_owner = USER
   AND NOT EXISTS (SELECT 1 FROM ops_object r
                    WHERE r.object_name = d.referenced_name AND r.object_type = d.referenced_type)
 ORDER BY 1, 3;
