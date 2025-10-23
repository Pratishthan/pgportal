package com.fonepaisa.fpportal.dto;
public class MerchantStoreList {
	private String name;
	private long ver;
	private String store_id;
	private String store_name;
	public MerchantStoreList(String name,long ver){
		this.name	= name;
		this.ver	= ver; 
	}
	public MerchantStoreList(){		
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public long getVer() {
		return ver;
	}
	public void setVer(long ver) {
		this.ver = ver;
	}
	public String getStore_id() {
		return store_id;
	}
	public void setStore_id(String store_id) {
		this.store_id = store_id;
	}
	public String getStore_name() {
		return store_name;
	}
	public void setStore_name(String store_name) {
		this.store_name = store_name;
	}
	
	
}