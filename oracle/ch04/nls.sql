SELECT parameter, value FROM nls_session_parameters
 WHERE parameter IN ('NLS_LANGUAGE', 'NLS_TERRITORY', 'NLS_DATE_FORMAT');
SELECT TO_DATE('2026/12/09', 'YYYY/MM/DD') AS ok FROM dual;
SELECT TO_DATE('09-DEC-26') AS ng FROM dual;
