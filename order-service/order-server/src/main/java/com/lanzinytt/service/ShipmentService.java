package com.lanzinytt.service;

import com.lanzinytt.dto.ShipmentQueryDTO;
import com.lanzinytt.entity.Shipment;
import com.lanzinytt.vo.PageVO;

public interface ShipmentService {

    void insert(Shipment shipment);

    Shipment query(Long id);

    void update(Shipment shipment);

    void delete(Long id);

    PageVO<Shipment> pageQuery(ShipmentQueryDTO shipmentQueryDTO);
}
