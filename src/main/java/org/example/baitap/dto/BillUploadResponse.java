package org.example.baitap.dto;

public class BillUploadResponse {
    private String url;
    public BillUploadResponse() {}
    public BillUploadResponse(String url) { this.url = url; }
    public String getUrl()         { return url; }
    public void   setUrl(String v) { this.url = v; }
}
