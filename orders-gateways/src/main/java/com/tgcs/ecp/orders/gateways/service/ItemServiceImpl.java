package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.api.handler.GetCatalogItemQueryHandler;
import com.tgcs.ecp.items.api.query.GetCatalogItemQuery;
import com.tgcs.ecp.items.api.query.GetCatalogItemQueryResponse;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class ItemServiceImpl implements ItemService
{
  private static final Logger logger = LoggerFactory.getLogger(ItemServiceImpl.class);

  private final GetCatalogItemQueryHandler catalogItemQueryHandler;
  private final CatalogItemMapper catalogItemMapper;

  public ItemServiceImpl(GetCatalogItemQueryHandler catalogItemQueryHandler, CatalogItemMapper catalogItemMapper)
  {
    this.catalogItemQueryHandler = Objects.requireNonNull(catalogItemQueryHandler);
    this.catalogItemMapper = Objects.requireNonNull(catalogItemMapper);
  }

  @Override
  public CatalogItem getItem(String itemId)
  {
    logger.trace("ItemServiceImpl::getItem");

    logger.trace("build catalogItemQuery");
    var query = GetCatalogItemQuery.builder()
        .catalogItemId(itemId)
        .build();

    logger.trace("execute catalogItemQuery");
    GetCatalogItemQueryResponse getCatalogItemResponse;
    try
    {
      getCatalogItemResponse = catalogItemQueryHandler.execute(query);
    }
    catch (Exception e)
    {
      logger.trace("exception from catalogItemQuery", e);
      throw e;
    }

    logger.trace("get catalogItemDto from catalogItemResponse");
    var catalogItemDto = getCatalogItemResponse.getCatalogItemDto();

    if (catalogItemDto == null)
    {
      logger.trace("Ooops itemNotFound Exception");
      throw new EcpException(OrdersText.itemNotFound(itemId));
    }

    logger.trace("ItemServiceImpl::getItem return catalogItem");
    return catalogItemMapper.convertToEntity(catalogItemDto);
  }
}
