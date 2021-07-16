package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.framework.common.exception.IdempotencyException;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
  public Optional<Order> findById(OrderId id, int entityVersion)
  {
    Objects.requireNonNull(id);

    return findById(id).map(recordFound -> idempotencyCheck(recordFound, entityVersion));
  }

  @Override
  public void deleteById(OrderId id)
  {
    repository.deleteById(Objects.requireNonNull(id).getValue());
  }

  @Override
  public Order save(Order order)
  {
    Objects.requireNonNull(order);

    // TODO: Record versioning needs to be reviewed (see Story B-62783)
    findById(order.getId()).ifPresent((repoOrder) -> {
      if (repoOrder.getMetadata().getEntityVersion() != order.getMetadata().getEntityVersion())
      {
        String error = "Idempotency error, order is at a different version";
        logger.error(error);
        throw new IdempotencyException();
      }

      order.updateMetadata();
    });

    var dto = mapper.convertToDto(order);
    return mapper.convertToEntity(repository.save(dto));
  }

  /**
   * This utility method checks the version of the retrieved Root Aggregate against the provided one in the request.
   * If the check fails an Idempotency Exception is raised.
   *
   * @param recordFound The Root Aggregate to be checked.
   * @param entityVersion The version provided in the request.
   * @return The Root Aggregate matching the version requested.
   */
  private Order idempotencyCheck(Order recordFound, int entityVersion)
  {
    if (entityVersion != recordFound.getMetadata().getEntityVersion())
    {
      throw new IdempotencyException();
    }

    return recordFound;
  }
}
