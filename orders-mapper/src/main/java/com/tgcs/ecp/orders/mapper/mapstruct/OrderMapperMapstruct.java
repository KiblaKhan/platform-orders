package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.model.common.CurrencyAmountDto;
import com.tgcs.ecp.model.common.MultilingualTextDto;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, uses = CatalogItemMapper.class)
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

  //region utility methods for CurrencyAmount
  default CurrencyAmount mapFromDto(CurrencyAmountDto amountDto)
  {
    return new CurrencyAmount(Currency.getInstance(!Objects.isNull(amountDto.getCurrencyCode()) ? amountDto.getCurrencyCode() : "EUR"),
            amountDto.getAmount());
  }

  default CurrencyAmountDto mapToDto(CurrencyAmount amount)
  {
    return CurrencyAmountDto.builder()
            .currencyCode(amount.getCurrency().getCurrencyCode())
            .amount(amount.getAmount())
            .build();
  }

  @Mapping(target = "scale", ignore = true)
  default BigDecimal map(CurrencyAmount value)
  {
    return (value != null) ? value.getAmount() : null;
  }


  default CurrencyAmount map(BigDecimal value)
  {
    return (value != null) ? new CurrencyAmount(Currency.getInstance("EUR"), value) : new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
  }


  //endregion

  // region MultilingualText

  default Map<String, MultilingualTextDto> mapNlsToDto(MultilingualText value)
  {
    var map =  new HashMap<String, MultilingualTextDto>();

    if (value != null)
    {
      value.getTranslations()
              .forEach((k, v) -> map.put(k, MultilingualTextDto.builder().text(v.getText()).languageCode(v.getLocale()).build()));
    }

    return map;
  }

  default MultilingualText mapNlsDtoToNls(Map<String, MultilingualTextDto> value)
  {
    var response = MultilingualText.newBuilder().build();

    value.forEach((k, v) -> response.addTranslation(v.getLanguageCode(), v.getText()));

    return response;
  }


  //endregion

}
