package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.MetadataDto;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Example;

import java.util.Objects;
import java.util.Optional;

public class OrdersRepositoryImpl implements OrdersRepository
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersRepositoryImpl.class);

  private final SpringDataOrdersRepository repository;
  private final OrderMapper mapper;

  public OrdersRepositoryImpl(SpringDataOrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Optional<Order> findById(OrderId id)
  {
    return repository.findById(Objects.requireNonNull(id).getValue()).map(mapper::convertToEntity);
  }

  @Override
  public Optional<Order> findByIdAndEntityVersion(OrderId id, Integer entityVersion)
  {
    MetadataDto metadata = MetadataDto.builder().entityVersion(entityVersion).build();
    OrderDto order = OrderDto.builder().orderId(id.getValue()).metadata(metadata).build();

    return repository.findOne(Example.of(order)).map(mapper::convertToEntity);
  }

  @Override
  public void deleteById(OrderId id)
  {
    repository.deleteById(Objects.requireNonNull(id).getValue());
  }

  @Override
  public Order save(Order order)
  {
    if (order == null)
    {
      return null;
    }

    var repoOrder = findById(order.getId());
    if (repoOrder.isPresent())
    {
      if (repoOrder.get().getMetadata().getEntityVersion() == order.getMetadata().getEntityVersion())
      {
        order.updateMetadata();
      }
      else
      {
        String error = "Idempotency error, order is at a different version";
        logger.error(error);
        throw new RuntimeException(error);
      }
    }

    var dto = mapper.convertToDto(order);
    return mapper.convertToEntity(repository.save(dto));
  }
}
