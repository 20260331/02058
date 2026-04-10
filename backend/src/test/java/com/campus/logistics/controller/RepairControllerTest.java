package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.RepairOrderDTO;
import com.campus.logistics.entity.RepairOrder;
import com.campus.logistics.service.RepairService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepairControllerTest {

    @Mock
    private RepairService repairService;

    @InjectMocks
    private RepairController repairController;

    @Test
    void testGetOrders() {
        PageResult<RepairOrder> pageResult = new PageResult<>();
        pageResult.setRecords(List.of(new RepairOrder()));
        pageResult.setTotal(5L);

        when(repairService.getOrders(1, 10, null, null, null, null)).thenReturn(pageResult);

        Result<PageResult<RepairOrder>> result = repairController.getOrders(1, 10, null, null, null, null);

        assertEquals(200, result.getCode());
        assertEquals(5L, result.getData().getTotal());
        verify(repairService, times(1)).getOrders(1, 10, null, null, null, null);
    }

    @Test
    void testGetOrderById() {
        RepairOrder order = new RepairOrder();
        order.setId(1L);
        order.setTitle("测试报修");

        when(repairService.getOrderById(1L)).thenReturn(order);

        Result<RepairOrder> result = repairController.getOrderById(1L);

        assertEquals(200, result.getCode());
        assertEquals("测试报修", result.getData().getTitle());
        verify(repairService, times(1)).getOrderById(1L);
    }

    @Test
    void testCreateOrder() {
        RepairOrderDTO dto = new RepairOrderDTO();
        dto.setTitle("水管漏水");
        dto.setDescription("卫生间水管漏水");
        dto.setRepairTypeId(1);
        dto.setLocation("1号楼");

        doNothing().when(repairService).createOrder(dto);

        Result<Void> result = repairController.createOrder(dto);

        assertEquals(200, result.getCode());
        assertEquals("报修提交成功", result.getMessage());
        verify(repairService, times(1)).createOrder(dto);
    }

    @Test
    void testAssignOrder() {
        doNothing().when(repairService).assignOrder(1L, 4L);

        Result<Void> result = repairController.assignOrder(1L, 4L);

        assertEquals(200, result.getCode());
        assertEquals("分配成功", result.getMessage());
        verify(repairService, times(1)).assignOrder(1L, 4L);
    }

    @Test
    void testCompleteOrder() {
        doNothing().when(repairService).completeOrder(1L);

        Result<Void> result = repairController.completeOrder(1L);

        assertEquals(200, result.getCode());
        assertEquals("完成成功", result.getMessage());
        verify(repairService, times(1)).completeOrder(1L);
    }

    @Test
    void testCancelOrder() {
        doNothing().when(repairService).cancelOrder(1L);

        Result<Void> result = repairController.cancelOrder(1L);

        assertEquals(200, result.getCode());
        assertEquals("取消成功", result.getMessage());
        verify(repairService, times(1)).cancelOrder(1L);
    }
}