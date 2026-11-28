UPDATE sys_dept SET dept_name='MyHealthy 运营中心' WHERE dept_name='若依科技';
UPDATE sys_dept SET leader='项目运营组' WHERE leader='若依';
UPDATE sys_menu SET menu_name='产品首页', path='/index', visible='1', status='1', remark='历史外链已停用' WHERE menu_id=4 AND (menu_name='若依官网' OR path LIKE '%ruoyi.vip%');
UPDATE sys_notice SET notice_title='产品更新通知', notice_content='请关注产品功能更新。' WHERE notice_title LIKE '%若依新版本%';
UPDATE sys_notice SET notice_title='系统维护通知', notice_content='维护时间以最新公告为准。' WHERE notice_title LIKE '%若依系统%';
UPDATE gen_table SET function_author='MyHealthy' WHERE LOWER(function_author)='ruoyi' OR function_author='若依';
