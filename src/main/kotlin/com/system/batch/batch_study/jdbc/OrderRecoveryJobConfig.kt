// package com.system.batch.batch_study.jdbc
//
// import org.springframework.batch.core.Job
// import org.springframework.batch.core.Step
// import org.springframework.batch.core.job.builder.JobBuilder
// import org.springframework.batch.core.repository.JobRepository
// import org.springframework.batch.core.step.builder.StepBuilder
// import org.springframework.batch.item.ItemProcessor
// import org.springframework.batch.item.database.JdbcBatchItemWriter
// import org.springframework.batch.item.database.JdbcPagingItemReader
// import org.springframework.batch.item.database.Order
// import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder
// import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder
// import org.springframework.context.annotation.Bean
// import org.springframework.context.annotation.Configuration
// import org.springframework.jdbc.datasource.DataSourceTransactionManager
// import java.time.LocalDateTime
// import javax.sql.DataSource
//
// @Configuration
// class OrderRecoveryJobConfig {
//
//     @Bean
//     fun orderRecoveryJob(jobRepository: JobRepository, orderRecoveryStep: Step): Job {
//         return JobBuilder("orderRecoveryJob", jobRepository)
//             .start(orderRecoveryStep)
//             .build()
//     }
//
//     @Bean
//     fun orderRecoveryStep(
//         jobRepository: JobRepository,
//         transactionManager: DataSourceTransactionManager,
//         compromisedOrderReader: JdbcPagingItemReader<HackedOrder>,
//         orderStatusProcessor: ItemProcessor<HackedOrder, HackedOrder>,
//         orderStatusWriter: JdbcBatchItemWriter<HackedOrder>,
//     ): Step {
//         return StepBuilder("orderRecoveryStep", jobRepository)
//             .chunk<HackedOrder, HackedOrder>(10, transactionManager)
//             .reader(compromisedOrderReader)
//             .processor(orderStatusProcessor)
//             .writer(orderStatusWriter)
//             .build()
//     }
//
//     @Bean
//     fun compromisedOrderReader(dataSource: DataSource): JdbcPagingItemReader<HackedOrder> {
//         return JdbcPagingItemReaderBuilder<HackedOrder>()
//             .name("compromisedOrderReader")
//             .dataSource(dataSource)
//             .pageSize(10)
//             .selectClause("SELECT id, customer_id, order_datetime, status, shipping_id")
//             .fromClause("FROM orders")
//             .whereClause("WHERE (status = 'SHIPPED' and shipping_id is null) or (status = 'CANCELLED' and shipping_id is not null)")
//             .sortKeys(mapOf("id" to Order.ASCENDING))
//             .dataRowMapper(HackedOrder::class.java)
//             .build()
//     }
//
//     @Bean
//     fun orderStatusProcessor(): ItemProcessor<HackedOrder, HackedOrder> {
//         return ItemProcessor { hackedOrder ->
//             val status = if (hackedOrder.shippingId.isNullOrBlank()) {
//                 "READY_FOR_SHIPMENT"
//             } else {
//                 "SHIPPED"
//             }
//             hackedOrder.copy(status = status)
//         }
//     }
//
//     @Bean
//     fun orderStatusWriter(dataSource: DataSource): JdbcBatchItemWriter<HackedOrder> {
//         return JdbcBatchItemWriterBuilder<HackedOrder>()
//             .dataSource(dataSource)
//             .sql("UPDATE orders SET status = :status Where id = :id")
//             .beanMapped()
//             .assertUpdates(true)
//             .build()
//     }
//
//     data class HackedOrder(
//         val id: Long,
//         val customerId: Long,
//         val orderDatetime: LocalDateTime,
//         val status: String,
//         val shippingId: String? = null,
//     )
// }
//
// /**
//  * JDBC 예제
//  * JDBC reader/writer 예제: 해킹된 쇼핑몰 서버 복구 작전
//  * 시나리오
//  *
//  * 우리의 미션은 해킹당한 쇼핑몰의 주문 시스템을 복구하는 것이다. 해커들이 주문 데이터베이스를 조작하여 정상적으로 처리 완료된 주문들을 CANCELLED로 바꾸거나,
//  * 배송도 안된 주문을 SHIPPED로 변경해놓는 등 시스템을 완전히 망가뜨려놓았다.
//  *
//  * 우리는 JDBC reader/writer를 무기로 삼아 이 혼돈을 바로잡을 것이다.💀
//  *
//  * 시스템 복구 작전 개요
//  * 우리의 배치 작업은 다음과 같은 작전 단계로 진행된다.
//  *
//  * JdbcPagingItemReader로 해커가 조작한 주문들을 식별한다. (주문 상태가 비정상적으로 SHIPPED 또는 CANCELLED로 변경된 주문)
//  * ItemProcessor에서 각 주문의 실제 배송 이력(shipping_id 존재 여부)을 기준으로 올바른 상태를 판단한다. (shipping_id가 없다면 READY_FOR_SHIPMENT로, 있다면 SHIPPED로 변경)
//  * JdbcBatchItemWriter로 ItemProcessor에서 결정된 정상 상태를 데이터베이스에 반영한다.
//  *
//  * 테스트 코드 (해킹당한 테이블 생성 및 데이터 세팅)
//  * -- 테이블 생성
//  * CREATE TABLE orders (
//  *     id BIGSERIAL PRIMARY KEY,
//  *     customer_id BIGINT NOT NULL,
//  *     order_datetime TIMESTAMP NOT NULL,
//  *     status VARCHAR(20) NOT NULL,
//  *     shipping_id VARCHAR(50)
//  * );
//  *
//  * -- 테스트 데이터 삽입
//  * INSERT INTO orders (customer_id, order_datetime, status, shipping_id)
//  * SELECT
//  *     floor(random() * 100 + 1),
//  *     NOW() - (random() * INTERVAL '30 days'),
//  *     CASE
//  *         WHEN rn <= 10 THEN 'READY_FOR_SHIPMENT'
//  *         WHEN rn <= 20 THEN 'SHIPPED'
//  *         WHEN rn <= 20 THEN 'CANCELLED'
//  *         ELSE 'CANCELLED'
//  *     END,
//  *     CASE
//  *         WHEN rn <= 10 THEN NULL
//  *         WHEN rn <= 20 THEN NULL
//  *         ELSE 'SHIP-' || LPAD(CAST(rn AS VARCHAR), 8, '0')
//  *     END
//  * FROM (
//  *     SELECT GENERATE_SERIES(1, 30) AS rn
//  * ) AS series;
//  *
//  * 이후 수행
//  * ./gradlew bootRun --args='--spring.batch.job.name=orderRecoveryJob'
//  */
