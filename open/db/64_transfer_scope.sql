-- 운영 대상 객체 목록(OPS_OBJECT)과 실제 객체를 비교한다. TOBE로 접속해 실행한다.
-- 목록에 없는 객체는 전환용으로 만든 것이므로 정리 대상이고, 목록에만 있는 객체는 만들지 않은 것이다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN object_name FORMAT A22
COLUMN object_type FORMAT A10
COLUMN status      FORMAT A16
WITH actual AS (
  SELECT object_name, object_type FROM user_objects
   WHERE object_type IN ('TABLE', 'VIEW', 'PROCEDURE')
  UNION ALL
  SELECT job_name, 'JOB' FROM user_scheduler_jobs
)
SELECT NVL(a.object_name, o.object_name) object_name,
       NVL(a.object_type, o.object_type) object_type,
       CASE WHEN o.object_name IS NULL THEN '목록에 없음'
            WHEN a.object_name IS NULL THEN '실제로 없음'
            ELSE '운영 대상' END status
  FROM actual a
  FULL OUTER JOIN ops_object o ON o.object_name = a.object_name AND o.object_type = a.object_type
 ORDER BY CASE WHEN o.object_name IS NULL THEN 1 WHEN a.object_name IS NULL THEN 2 ELSE 3 END, 2, 1;
