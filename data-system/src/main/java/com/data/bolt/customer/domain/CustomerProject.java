package com.data.bolt.customer.domain;

import com.data.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Size;


/**
 * 客户项目对象 customer_project
 *
 * @author ruoyi
 * @date 2023-10-13
 */
public class CustomerProject extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 项目名称
     */
    @Size(max = 50, min = 1, message = "项目名称不能为空且不大于50字符")
    private String proName;

    /**
     * 项目编码
     */
    @Size(max = 20, min = 1, message = "项目编码不能为空且不大于20字符")
    private String proCode;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setProName(String proName) {
        this.proName = proName;
    }

    public String getProName() {
        return proName;
    }

    public void setProCode(String proCode) {
        this.proCode = proCode;
    }

    public String getProCode() {
        return proCode;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("proName", getProName())
                .append("proCode", getProCode())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
