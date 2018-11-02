package com.gizwits.lease.util;

import com.gizwits.lease.product.dao.ProductDao;
import com.gizwits.lease.product.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 有些项目有特殊的需求，但还是要接入我们租赁Saas平台，所以只能针对特殊的pk做特殊的处理
 */
@Component
public class SpecialProduct {

	private static ProductDao productDao;

	private static Integer BOLIWEI_BATTERY_PID;

	public static final String BOLIWEI_BATTERY_PK = "7245c275e5f445d8beb4d51175828561";
	public static final String BOLIWEI_CABINET_PK = "6e58471b4e234dc3a07b7482ea7f74ab";
	//宝保 6e58471b4e234dc3a07b7482ea7f74ab
	//骑士换电181a2eb9c8964764ad87525897ec2c27

	public static Integer getBoliweiBatteryPid() {
		if (BOLIWEI_BATTERY_PID == null) {
			Product product = new Product();
			product.setGizwitsProductKey(SpecialProduct.BOLIWEI_BATTERY_PK);
			product.setIsDeleted(0);
			product = productDao.selectOne(product);
			if(product == null) return null;
			BOLIWEI_BATTERY_PID = product.getId();
		}
		return BOLIWEI_BATTERY_PID;
	}

	@Autowired
	public void setProductDao(ProductDao productDao) {
		SpecialProduct.productDao = productDao;
	}
}
