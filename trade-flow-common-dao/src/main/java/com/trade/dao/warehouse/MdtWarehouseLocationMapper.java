package com.trade.dao.warehouse;

import com.trade.model.warehouse.WarehouseLocationState;
import org.apache.ibatis.annotations.Param;

public interface MdtWarehouseLocationMapper {

    WarehouseLocationState selectForShareById(@Param("locationId") Long locationId);
}