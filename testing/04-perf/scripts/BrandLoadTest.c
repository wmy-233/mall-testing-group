Action()
{
    // 1. 防截断设置（防 Token 太长）
    web_set_max_html_param_len("4096");
    web_add_auto_header("Accept-Encoding", "identity");

    // 2. 关联登录返回的 token（使用 LR12 兼容的文本截取法）
    web_reg_save_param("token",
        "LB=\"token\":\"",
        "RB=\"",
        "Ordinal=1",
        LAST);

    // 3. 检查点：确保登录返回里出现了 token
    web_reg_find("Text=\"token\"", "SaveCount=login_ok", LAST);

    // 4. 登录事务
    lr_start_transaction("login");
    web_custom_request("login_request",
        "URL=http://localhost:8080/admin/login",
        "Method=POST",
        "Resource=0",
        "EncType=application/json",
        "Body={\"username\":\"admin\",\"password\":\"macro123\"}",
        LAST);
    lr_end_transaction("login", LR_AUTO);

    // 5. 打印出抓到的 Token（调试用）
    lr_output_message("token = %s", lr_eval_string("{token}"));

    lr_think_time(2);

    // 6. 使用动态 Token 请求列表
    web_add_header("Authorization", "Bearer {token}");

    // 7. 检查点：确保返回了 code:200
    web_reg_find("Text=\"code\":200", "SaveCount=list_ok", LAST);

    // 8. 品牌列表事务
    lr_start_transaction("brand_list");
    web_url("brand_list_request",
        "URL=http://localhost:8080/brand/list?pageNum=1&pageSize=5",
        "Resource=0",
        LAST);
    lr_end_transaction("brand_list", LR_AUTO);

    lr_think_time(2);
    return 0;
}
