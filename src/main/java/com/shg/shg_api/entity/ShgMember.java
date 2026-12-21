
package com.shg.shg_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "shg_members")
public class ShgMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "branch")
    private String branch;

    @Column(name = "shg_name")
    private String shgName;

    @Column(name = "vo_name")
    private String voName;

    @Column(name = "account_no", nullable = false, unique = true)
    private String accountNo;

    @Column(name = "cm_name")
    private String cmName;

    @Column(name = "bk_name")
    private String bkName;

    @Column(name = "village_name")
    private String villageName;

    @Column(name = "panchayat_name")
    private String panchayatName;

    public ShgMember() {
    }

    public Integer getId() {
        return id;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getShgName() {
        return shgName;
    }

    public void setShgName(String shgName) {
        this.shgName = shgName;
    }

    public String getVoName() {
        return voName;
    }

    public void setVoName(String voName) {
        this.voName = voName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getCmName() {
        return cmName;
    }

    public void setCmName(String cmName) {
        this.cmName = cmName;
    }

    public String getBkName() {
        return bkName;
    }

    public void setBkName(String bkName) {
        this.bkName = bkName;
    }

    public String getVillageName() {
        return villageName;
    }

    public void setVillageName(String villageName) {
        this.villageName = villageName;
    }

    public String getPanchayatName() {
        return panchayatName;
    }

    public void setPanchayatName(String panchayatName) {
        this.panchayatName = panchayatName;
    }
}
