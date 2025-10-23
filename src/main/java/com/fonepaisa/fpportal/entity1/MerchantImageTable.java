package com.fonepaisa.fpportal.entity1;

import java.sql.Blob;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "RESOURCE_MANAGEMENT_TABLE")
public class MerchantImageTable {
    private String instnId   = "";
    private Date uploadTime;
    private String fileName  = "";
    private String mimeType  = "";
    private String fileSize  = "";
    private Blob file;
    
    @Id
    @Size(max=15, message="Institution ID can not be longer than 10 characters")
    @NotNull(message="Merchant ID can't be null")
    @Column(name = "KEY")
    public String getInstnId() {
        return instnId;
    }
    public void setInstnId(String instnId) {
        this.instnId = instnId;
    }
    @Column(name = "CREATED_AT")
    public Date getUploadTime() {
        return uploadTime;
    }
    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
    
    @Column(name = "FILE_NAME")
    public String getFileName() {
        return fileName;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    @Column(name = "MIME_TYPE")
    public String getMimeType() {
        return mimeType;
    }
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    @Column(name = "RESOURCE")
    public Blob getFile() {
        return file;
    }
    public void setFile(Blob file) {
        this.file = file;
    }
    @Override
    public String toString() {
        return "MerchantImageTable [instnId=" + instnId + ", uploadTime=" + uploadTime
                + ", fileName=" + fileName + ",fileSize=" + fileSize
                + ", mimeType=" + mimeType + ", file=" + file
                + "]";
    }
    @Column(name = "FILE_SIZE")
    public String getFileSize() {
        return fileSize;
    }
    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }
}
