package io.toolisticon.kotlin.avro.repository

import io.toolisticon.kotlin.avro.TestFixtures.loadAvroSchema
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test


internal class AvroSchemaResolverMutableMapTest {

  @Test
  fun `empty instance`() {
    assertThat(AvroSchemaResolverMutableMap.EMPTY).isEmpty()
  }

  @Test
  fun `init with single schema`() {
    val schema = loadAvroSchema("avro/lib/test/event/BankAccountCreated.avsc")
    assertThat(AvroSchemaResolverMutableMap(schema)).hasSize(1)
  }

  @Test
  fun `add schema`() {
    val schema = loadAvroSchema("avro/lib/test/event/BankAccountCreated.avsc")
    val resolver = AvroSchemaResolverMutableMap(schema)
    assertThat(resolver).hasSize(1)
    resolver.plus(loadAvroSchema("avro/lib/test/dummy/NestedDummy.avsc"))
    assertThat(resolver).hasSize(2)
  }

  @Test
  fun `empty instances have independent stores`() {
    val first = AvroSchemaResolverMutableMap.EMPTY
    val second = AvroSchemaResolverMutableMap.EMPTY

    first + loadAvroSchema("avro/lib/test/event/BankAccountCreated.avsc")

    assertThat(first).hasSize(1)
    assertThat(second).isEmpty()
    assertThat(AvroSchemaResolverMutableMap.EMPTY).isEmpty()
  }

  @Test
  fun `constructing from schema does not mutate another resolver`() {
    val empty = AvroSchemaResolverMutableMap.EMPTY

    val resolver = AvroSchemaResolverMutableMap(loadAvroSchema("avro/lib/test/event/BankAccountCreated.avsc"))

    assertThat(resolver).hasSize(1)
    assertThat(empty).isEmpty()
    assertThat(AvroSchemaResolverMutableMap.EMPTY).isEmpty()
  }

  @Test
  fun `conversion from immutable resolver uses an independent store`() {
    val schema = loadAvroSchema("avro/lib/test/event/BankAccountCreated.avsc")
    val source = AvroSchemaResolverMap(schema)
    val empty = AvroSchemaResolverMutableMap.EMPTY

    val converted = source.toMutableMap()
    converted + loadAvroSchema("avro/lib/test/dummy/NestedDummy.avsc")

    assertThat(source).hasSize(1)
    assertThat(converted).hasSize(2)
    assertThat(empty).isEmpty()
    assertThat(AvroSchemaResolverMutableMap.EMPTY).isEmpty()
  }
}
