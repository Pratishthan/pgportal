package com.fonepaisa.portal.common;

import org.junit.Test;

import com.fonepaisa.portal.exception.PortalException;

public class EncryptionTest {

	
	@Test
	public void testdec() {
		String compressObj = "H4sIAAAAAAAAAGWRzW7CMBCEX6XyGSEn1AS4IapKSIVDe2wry7HX1GrsUP9QIcS7dxOTCtpTdr54x+PdEzmAJwtSjCkZEaOw7L4uRMd7tZzMKiQKDkZCRp2O7Sc4rBUrpZ6LkhUzzSZ0XjEFTNaymMKE1XMNlVCC6Sm2BLNz2V7byFMAf7nhYbPeIv1PorGQOzyEPZet6mRFKR2QDTskz\\/CVIMS7bxHuQpISQtCp6c\\/0P7JrSafsafny2HPZeoWGyUWyKEYEvG\\/9oClmzS5XJyx4+SFcvJnKxT+QxevpJuNtPlQ8RBFT4LpB4FLTjIiQMnIn+iduWmXIgJKt807KyT3rqL2koGOMpgH4QFAaHeRw63q1XuFwaFmW2FaDuywMxV4cLWB6Dxo8OPkbMg9IifiH9I1bE4qiW10fHsFbonn6sY2iuc4RvXABvXk87vss3Uaj716TjW1bmwa4a7MEK0zTlef38w8csbwNhQIAAA==\",\"I\":\"H4sIAAAAAAAAAH2Ry2rDMBBF\\/0XrEPyo8tqFlEKgyabLtghZGiWilpxKo0AI+fdKVgwOLfXGcw\\/c0Z2ZKzmDIytSTgsyIVrGMv2tR8t6ta4X80gknLWAjJLG7gtsrCWthFryipYLRetiOacSqGhEOYOaNksFcy45VbNo8fpgc3tlkAUP7v7C8267j\\/Q3QW0gOxz4ExOdHEvjD4P6DuAxe6tiRl\\/Xby89F52T0RYsklUxIeBc50baByHA+xEx4MSRW3yY\\/d7fk9X79f8kzCPH4JlqI7ChbSeEC4HM8n6QXSc1GVAwTd58VT\\/RRE1OURbTGEQBsIFEqZUXw6vbzXZTxK+qqmhrwN7PEsWJXwzE9A4UOLACHhckOcIfK9trX5bpQH34CD5C6t9fGXk7zoGOWx97M7yc+izpbujSNLmx6RrdArNdlmC4blN5+7z9AMdVxQdrAgAA\",\"__file_name\":\"funds_transfer.xlsx\",\"__records\":\"H4sIAAAAAAAAAIuuVnJ0dg6J93P0dVWyUvLNT8lU0oEKhfo6uQYBBQ2NjE1MgaKebsHO8c7+LiCFns6ezgZAYGRkBJRxcvVzjfd0AYqDNPv6h\\/qFgPQZAHnx8ZkpFUAOiB3kGhjqGhwCUemXWWxoqFQbCwD8TqeHggAAAA==\",\"__headers\":\"H4sIAAAAAAAAAD3KQQrAIAxE0bu47iU0HUEwSatxUUrJ\\/W9RhdLdH+bdoeEc6OZlD1uIROYyOKHNVXInJ93xP5FXJwg+zzrEZliL0jOa23UswppKhYvOBsdSl39eRMDKGm4AAAA=";
		try {
			System.out.println(CommonUtil.decompressJSONObject(compressObj).toJSONString());
		} catch (PortalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
