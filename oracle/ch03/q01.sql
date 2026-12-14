SELECT resource_name, limit FROM dba_profiles
 WHERE profile = 'DEFAULT' AND resource_type = 'PASSWORD' ORDER BY 1;
