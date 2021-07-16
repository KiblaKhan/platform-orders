package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.framework.mapper.mappers.CommonMapperMapStruct;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import com.tgcs.ecp.orders.model.OrderTotalDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;


@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, uses = { CommonMapperMapStruct.class, CatalogItemMapper.class,
    EntryMethodMapperMapstruct.class })
public interface OrderMapperMapstruct extends OrderMapper
{
  @Mapping(target = "orderId", source = "id.value")
  @Mapping(target = "currencyCode", source = "currency")
  OrderDto convertToDto(Order order);

  @Mapping(target = "orderItemId", source = "id.value")
  @Mapping(target = "parentOrderItemId", source = "parentOrderItemId.value")
  @Mapping(target = "currencyCode", source = "currency")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "orderPaymentId", source = "id.value")
  @Mapping(target = "tender.tenderId", source = "tender.tenderId.value")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "currencyCode", source = "currency")
  OrderTotalDto convertToDto(OrderTotal total);

  @Mapping(target = "orderId", source = "orderId")
  @Mapping(target = "currency", source = "currencyCode")
  @Mapping(target = "items", source = ".")
  @Mapping(target = "payments", source = ".")
  Order convertToEntity(OrderDto order);

  @Mapping(target = "catalogItem", source = "item")
  @Mapping(target = "currency", source = "item.currencyCode")
  OrderItem convertToEntity(OrderItemDto item);

  OrderPayment convertToEntity(OrderPaymentDto payment);

  @Mapping(target = "currency", source = "currencyCode")
  OrderTotal convertToEntity(OrderTotalDto total);


  //  @Mapping(target = "salesUnitOfMeasure", source = "salesUnitOfMeasure.uom")
  //  @Mapping(target = "itemId", source = "id.value")
  //  @Mapping(target = "catalogId", source = "catalogId.value")
  //  CatalogItemDto convertToCatalogItemDto(CatalogItem entity);
  //
  //  @Mapping(target = "catalogItemId", source = "itemId")
  //  @Mapping(target = "salesUnitOfMeasure.uom", source = "salesUnitOfMeasure")
  //  CatalogItem catalogItemDtoToCatalogItem(CatalogItemDto itemDto);

  //  @Mapping(target = "description", ignore = true)
  //  UnitOfMeasure stringToUnitOfMeasure(String uom);

  // region linked items

  //  default List<String> mapLinkedItemsToDto(List<ItemLink> linkedItems)
  //  {
  //    List<String> linkedItemsDto = new ArrayList<>();
  //
  //    if (linkedItems != null)
  //    {
  //      for (ItemLink itemLink : linkedItems)
  //      {
  //        linkedItemsDto.add(itemLink.getCatalogItemId().getValue());
  //      }
  //    }
  //
  //    return linkedItemsDto;
  //  }


  //  default List<ItemLink>  mapLinkedItemsFromDto(List<String> linkedItemsDto)
  //  {
  //    var linkedItems = new ArrayList<ItemLink>();
  //
  //    if (linkedItemsDto != null)
  //    {
  //      for (String linkedItem : linkedItemsDto)
  //      {
  //        linkedItems.add(ItemLink.newBuilder().catalogItemId(linkedItem).build());
  //      }
  //    }
  //
  //    return linkedItems;
  //
  //  }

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


  default OrderPayments mapPaymentsFromDto(OrderDto order)
  {
    var payments = new OrderPayments(Currency.getInstance(order.getCurrencyCode()));

    if (order.getPayments() != null)
    {
      for (OrderPaymentDto paymentDto : order.getPayments())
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

  default OrderItems mapItemsFromDto(OrderDto order)
  {
    OrderItems items = new OrderItems(Currency.getInstance(order.getCurrencyCode()));

    if (order.getItems() != null)
    {
      for (OrderItemDto itemDto : order.getItems())
      {
        items.addOrderItem(convertToEntity(itemDto));
      }
    }
    return items;
  }

  // endregion
}
