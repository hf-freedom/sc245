package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.entity.Shipment;
import com.agriculture.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shipments")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    @PostMapping
    public Result<Shipment> createShipment(@RequestParam String orderId,
                                            @RequestParam String logisticsCompany,
                                            @RequestParam String trackingNo) {
        try {
            Shipment shipment = shipmentService.createShipment(orderId, logisticsCompany, trackingNo);
            return Result.success(shipment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Shipment> getShipment(@PathVariable String id) {
        Shipment shipment = shipmentService.getShipment(id);
        if (shipment == null) {
            return Result.error("发货单不存在");
        }
        return Result.success(shipment);
    }

    @GetMapping
    public Result<List<Shipment>> getAllShipments() {
        return Result.success(shipmentService.getAllShipments());
    }

    @PutMapping("/{id}/ship")
    public Result<Shipment> ship(@PathVariable String id,
                                  @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            Shipment shipment = shipmentService.ship(id, operator);
            if (shipment == null) {
                return Result.error("发货单不存在");
            }
            return Result.success(shipment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/order/{orderId}")
    public Result<List<Shipment>> getShipmentsByOrder(@PathVariable String orderId) {
        return Result.success(shipmentService.getShipmentsByOrder(orderId));
    }
}
