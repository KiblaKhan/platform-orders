package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.framework.mapper.mappers.CommonMapperMapStruct;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.ArrayList;
import java.util.List;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, uses = { CommonMapperMapStruct.class, CatalogItemMapper.class })
public interface OrderMapperMapstruct extends OrderMapper
{
  @Mapping(target = "orderId", source = "id.value")
  OrderDto convertToDto(Order order);

  @Mapping(target = "orderItemId", source = "id.value")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "orderPaymentId", source = "id.value")
  @Mapping(target = "tender.tenderId", source = "tender.tenderId.value")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "orderId", source = "orderId")
  Order convertToEntity(OrderDto order);

  @Mapping(target = "orderItemId", source = "orderItemId")
  @Mapping(target = "catalogItem", source = "item")
  OrderItem convertToEntity(OrderItemDto item);

  @Mapping(target = "orderPaymentId", source = "orderPaymentId")
  @Mapping(target = "tender.tenderId", source = "tender.tenderId")
  OrderPayment convertToEntity(OrderPaymentDto payment);


  // region OrderPayments

  default List<OrderPaymentDto> mapPaymentsToDto(OrderPayments payments)
  {
    List<OrderPaymentDto> paymentsDto = new ArrayList<>();

    if (payments != null)
    {
      for (OrderPayment payment : payments.getPayments())
      {
        paymentsDto.add(convertToDto(payment));
      }
    }

    return paymentsDto;
  }


  default OrderPayments mapPaymentsFromDto(List<OrderPaymentDto> paymentsDto)
  {
    var payments = new OrderPayments();

    if (paymentsDto != null)
    {
      for (OrderPaymentDto paymentDto : paymentsDto)
      {
        payments.addPayment(convertToEntity(paymentDto));
      }
    }

    return payments;

  }

  // endregion

  // region OrderItems

  default List<OrderItemDto> mapItemsToDto(OrderItems items)
  {
    List<OrderItemDto> itemsDto = new ArrayList<>();

    if (items != null)
    {
      for (OrderItem item : items.getItems())
      {
        itemsDto.add(convertToDto(item));
      }
    }
    return itemsDto;
  }

  default OrderItems mapItemsFromDto(List<OrderItemDto> itemsDto)
  {
    OrderItems items = new OrderItems();

    if (itemsDto != null)
    {
      for (OrderItemDto itemDto : itemsDto)
      {
        items.addOrderItem(convertToEntity(itemDto));
      }
    }
    return items;
  }

  // endregion



}
