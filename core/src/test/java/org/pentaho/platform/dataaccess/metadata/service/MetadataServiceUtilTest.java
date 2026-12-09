/*! ******************************************************************************
 *
 * Pentaho
 *
 * Copyright (C) 2026 by Pentaho Canada Inc. : http://www.pentaho.com
 *
 * Use of this software is governed by the Business Source License included
 * in the LICENSE.TXT file.
 *
 * Change Date: 2030-06-15
 ******************************************************************************/

package org.pentaho.platform.dataaccess.metadata.service;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;
import org.pentaho.metadata.model.Category;
import org.pentaho.metadata.model.LogicalColumn;
import org.pentaho.metadata.model.LogicalModel;
import org.pentaho.metadata.model.concept.types.AggregationType;
import org.pentaho.metadata.model.concept.types.DataType;
import org.pentaho.platform.dataaccess.metadata.model.impl.Column;
import org.pentaho.platform.dataaccess.metadata.model.impl.Model;

/**
 * PIR-1572: aggregation options must not duplicate the column's default aggregation.
 */
public class MetadataServiceUtilTest {

  @Test
  public void testDefaultSumIsNotDuplicated() {
    Column column = createColumn( Arrays.asList( AggregationType.SUM, AggregationType.AVERAGE,
      AggregationType.MINIMUM, AggregationType.MAXIMUM ), AggregationType.SUM );

    assertArrayEquals( new String[] { "SUM", "AVERAGE", "MINIMUM", "MAXIMUM" }, column.getAggTypes() );
    assertEquals( "SUM", column.getDefaultAggType() );
    assertEquals( "SUM", column.getSelectedAggType() );
  }

  @Test
  public void testExistingNonFirstDefaultIsNotDuplicated() {
    Column column = createColumn( Arrays.asList( AggregationType.SUM, AggregationType.AVERAGE ),
      AggregationType.AVERAGE );

    assertArrayEquals( new String[] { "SUM", "AVERAGE" }, column.getAggTypes() );
    assertEquals( "AVERAGE", column.getDefaultAggType() );
    assertEquals( "AVERAGE", column.getSelectedAggType() );
  }

  @Test
  public void testMissingDefaultIsAppended() {
    Column column = createColumn( Collections.singletonList( AggregationType.AVERAGE ), AggregationType.SUM );

    assertArrayEquals( new String[] { "AVERAGE", "SUM" }, column.getAggTypes() );
  }

  @Test
  public void testDefaultIsAddedWithoutAggregationList() {
    Column column = createColumn( null, AggregationType.SUM );

    assertArrayEquals( new String[] { "SUM" }, column.getAggTypes() );
  }

  @Test
  public void testDefaultIsAddedToEmptyAggregationList() {
    Column column = createColumn( Collections.emptyList(), AggregationType.SUM );

    assertArrayEquals( new String[] { "SUM" }, column.getAggTypes() );
  }

  @Test
  public void testImplicitNoneDefaultIsNotDuplicated() {
    Column column = createColumn( Collections.singletonList( AggregationType.NONE ), null );

    assertArrayEquals( new String[] { "NONE" }, column.getAggTypes() );
    assertEquals( "NONE", column.getDefaultAggType() );
    assertEquals( "NONE", column.getSelectedAggType() );
  }

  @Test
  public void testImplicitNoneDefaultIsAddedWithoutAggregationList() {
    Column column = createColumn( null, null );

    assertArrayEquals( new String[] { "NONE" }, column.getAggTypes() );
  }

  private Column createColumn( List<AggregationType> aggregations, AggregationType defaultAggregation ) {
    LogicalColumn logicalColumn = mock( LogicalColumn.class );
    when( logicalColumn.getDataType() ).thenReturn( DataType.NUMERIC );
    when( logicalColumn.getAggregationList() ).thenReturn( aggregations );
    when( logicalColumn.getAggregationType() ).thenReturn( defaultAggregation );

    Category category = mock( Category.class );
    when( category.getLogicalColumns() ).thenReturn( Collections.singletonList( logicalColumn ) );
    LogicalModel logicalModel = mock( LogicalModel.class );
    when( logicalModel.getCategories() ).thenReturn( Collections.singletonList( category ) );
    MetadataServiceUtil util = spy( new MetadataServiceUtil() );
    doReturn( "en" ).when( util ).getLocale();

    Model model = util.createThinModel( logicalModel, "domain" );
    return model.getCategories()[ 0 ].getColumns()[ 0 ];
  }
}
