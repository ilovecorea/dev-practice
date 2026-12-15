SELECT 'PROD_CD' AS cd_grp, a.prod_cd AS cd, COUNT(*) AS cnt
  FROM acct_mst a
 WHERE NOT EXISTS (SELECT 1 FROM cmm_cd c WHERE c.cd_grp = 'PROD_CD' AND c.cd = a.prod_cd)
 GROUP BY a.prod_cd
UNION ALL
SELECT 'ACCT_ST', a.acct_st, COUNT(*)
  FROM acct_mst a
 WHERE NOT EXISTS (SELECT 1 FROM cmm_cd c WHERE c.cd_grp = 'ACCT_ST' AND c.cd = a.acct_st)
 GROUP BY a.acct_st;
