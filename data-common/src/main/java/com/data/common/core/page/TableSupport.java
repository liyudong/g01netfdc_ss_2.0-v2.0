package com.data.common.core.page;

import com.data.common.constant.Constants;
import com.data.common.utils.ServletUtils;

/**
 * 表格数据处理
 * 
 * @author liuhaochen
 */
public class TableSupport
{
    /**
     * 封装分页对象
     */
    public static com.data.common.core.page.PageDomain getPageDomain()
    {
        com.data.common.core.page.PageDomain pageDomain = new com.data.common.core.page.PageDomain();
        pageDomain.setPageNum(ServletUtils.getParameterToInt(Constants.PAGE_NUM));
        pageDomain.setPageSize(ServletUtils.getParameterToInt(Constants.PAGE_SIZE));
        pageDomain.setOrderByColumn(ServletUtils.getParameter(Constants.ORDER_BY_COLUMN));
        pageDomain.setIsAsc(ServletUtils.getParameter(Constants.IS_ASC));
        return pageDomain;
    }

    public static com.data.common.core.page.PageDomain buildPageRequest()
    {
        return getPageDomain();
    }
}
