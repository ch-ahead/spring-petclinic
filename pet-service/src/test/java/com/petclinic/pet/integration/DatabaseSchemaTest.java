/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.petclinic.pet.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.petclinic.pet.PetServiceApplication;

/**
 * Test class to verify database schema and foreign key relationships.
 *
 * @author PetClinic Team
 */
@SpringBootTest(classes = PetServiceApplication.class)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.show-sql=true",
    "spring.sql.init.mode=never"
})
class DatabaseSchemaTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void testPetServiceDatabaseTablesExist() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        // Check if pets table exists
        ResultSet petsTable = metaData.getTables(null, null, "PETS", null);
        assertThat(petsTable.next()).isTrue();
        
        // Check if visits table exists
        ResultSet visitsTable = metaData.getTables(null, null, "VISITS", null);
        assertThat(visitsTable.next()).isTrue();
        
        // Check if types table exists
        ResultSet typesTable = metaData.getTables(null, null, "TYPES", null);
        assertThat(typesTable.next()).isTrue();
    }

    @Test
    void testPetTableHasOwnerIdColumn() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        ResultSet columns = metaData.getColumns(null, null, "PETS", "OWNER_ID");
        assertThat(columns.next()).isTrue();
        
        // Verify it's not nullable (foreign key reference)
        int nullable = columns.getInt("NULLABLE");
        assertThat(nullable).isEqualTo(DatabaseMetaData.columnNoNulls);
    }

    @Test
    void testVisitTableHasVetIdColumn() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        ResultSet columns = metaData.getColumns(null, null, "VISITS", "VET_ID");
        assertThat(columns.next()).isTrue();
    }

    @Test
    void testPetTableStructure() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        // Check required columns exist
        List<String> columnNames = new ArrayList<>();
        ResultSet columns = metaData.getColumns(null, null, "PETS", null);
        
        while (columns.next()) {
            columnNames.add(columns.getString("COLUMN_NAME"));
        }
        
        assertThat(columnNames).contains("ID", "NAME", "BIRTH_DATE", "TYPE_ID", "OWNER_ID");
    }

    @Test
    void testVisitTableStructure() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        // Check required columns exist
        List<String> columnNames = new ArrayList<>();
        ResultSet columns = metaData.getColumns(null, null, "VISITS", null);
        
        while (columns.next()) {
            columnNames.add(columns.getString("COLUMN_NAME"));
        }
        
        assertThat(columnNames).contains("ID", "VISIT_DATE", "DESCRIPTION", "VET_ID");
    }

    @Test
    void testForeignKeyRelationshipsExist() throws SQLException {
        DatabaseMetaData metaData = dataSource.getConnection().getMetaData();
        
        // Check foreign key from pets to types (via JPA annotations)
        ResultSet petTypeForeignKeys = metaData.getImportedKeys(null, null, "PETS");
        boolean hasTypeForeignKey = false;
        
        while (petTypeForeignKeys.next()) {
            String fkColumnName = petTypeForeignKeys.getString("FKCOLUMN_NAME");
            String pkTableName = petTypeForeignKeys.getString("PKTABLE_NAME");
            if ("TYPE_ID".equals(fkColumnName) && "TYPES".equals(pkTableName)) {
                hasTypeForeignKey = true;
                break;
            }
        }
        
        assertThat(hasTypeForeignKey).isTrue();
        
        // Check foreign key from visits to pets (via JPA annotations)
        ResultSet visitPetForeignKeys = metaData.getImportedKeys(null, null, "VISITS");
        boolean hasPetForeignKey = false;
        
        while (visitPetForeignKeys.next()) {
            String fkColumnName = visitPetForeignKeys.getString("FKCOLUMN_NAME");
            String pkTableName = visitPetForeignKeys.getString("PKTABLE_NAME");
            if ("PET_ID".equals(fkColumnName) && "PETS".equals(pkTableName)) {
                hasPetForeignKey = true;
                break;
            }
        }
        
        assertThat(hasPetForeignKey).isTrue();
    }
}