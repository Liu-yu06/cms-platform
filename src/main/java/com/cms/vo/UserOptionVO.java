package com.cms.vo;

import java.io.Serializable;

/**
 * 用户下拉选项视图对象。
 *
 * @author cms-auth
 */
public class UserOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 昵称 */
    private String nickname;

    public UserOptionVO() {
    }

    public UserOptionVO(Long id, String username, String nickname) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
