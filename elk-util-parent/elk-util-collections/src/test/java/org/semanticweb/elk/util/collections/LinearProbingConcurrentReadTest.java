/*
 * #%L
 * ELK Utilities Collections
 * $Id:$
 * $HeadURL:$
 * %%
 * Copyright (C) 2011 - 2026 Department of Computer Science, University of Oxford
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package org.semanticweb.elk.util.collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The lookups for reading while another thread adds terminate on a full table
 * and find what is stored.
 */
public class LinearProbingConcurrentReadTest {

	@Test(timeout = 5000)
	public void testFullTable() {
		// a table seen while full, before it is enlarged: no null to stop at
		Integer[] table = { 0, 1, 2, 3 };
		assertEquals(-1, LinearProbing.findPositionOnce(table, 4));
		assertEquals(2, LinearProbing.findPositionOnce(table, 2));
	}

	@Test
	public void testSetAndMap() {
		ArrayHashSet<Integer> set = new ArrayHashSet<Integer>();
		ArrayHashMap<Integer, String> map = new ArrayHashMap<Integer, String>();
		for (int i = 0; i < 1000; i += 2) {
			set.add(i);
			map.put(i, "v" + i);
		}
		for (int i = 0; i < 1000; i++) {
			assertEquals(i % 2 == 0, set.containsWhileAdding(i));
			if (i % 2 == 0) {
				assertEquals("v" + i, map.getWhileAdding(i));
			} else {
				assertNull(map.getWhileAdding(i));
			}
		}
		assertTrue(set.containsWhileAdding(0));
		assertFalse(new ArrayHashSet<Integer>().containsWhileAdding(0));
	}
}
