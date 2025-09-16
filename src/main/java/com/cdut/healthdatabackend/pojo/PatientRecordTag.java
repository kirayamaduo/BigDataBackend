package com.cdut.healthdatabackend.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

@TableName("patient_record_tags")
public class PatientRecordTag implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("record_id")
    private Long recordId;

    @TableField("tag_id")
    private Long tagId;

    // --- Getters and Setters ---
    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
}