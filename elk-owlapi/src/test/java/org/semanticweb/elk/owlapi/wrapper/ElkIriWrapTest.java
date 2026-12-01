/*
 * #%L
 * ELK OWL API Binding
 * 
 * $Id$
 * $HeadURL$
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
package org.semanticweb.elk.owlapi.wrapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.semanticweb.elk.owl.iris.ElkFullIri;
import org.semanticweb.owlapi.model.IRI;

public class ElkIriWrapTest {

	static final String[] IRIS = { "http://example.org/A",
			"http://example.org/", "http://example.org#", "urn:x",
			"http://www.w3.org/2002/07/owl#Thing",
			"http://example.org/äöü中",
			"http://example.org/ns/" + "verylongname".repeat(40),
			"http://example.org/a/b/c#d", "mailto:someone@example.org" };

	@Test
	public void testSameAsFullIri() {
		for (String s : IRIS) {
			ElkIriWrap wrap = new ElkIriWrap(IRI.create(s));
			ElkFullIri full = new ElkFullIri(s);
			assertEquals(s, s.hashCode(), wrap.hashCode());
			assertEquals(s, wrap.getFullIriAsString());
			assertTrue(s, wrap.equals(full));
			assertTrue(s, full.equals(wrap));
			assertTrue(s, wrap.equals(new ElkIriWrap(IRI.create(s))));
		}
	}

	@Test
	public void testOrderAsFullIri() {
		for (String s : IRIS) {
			for (String t : IRIS) {
				int expected = Integer.signum(s.compareTo(t));
				ElkIriWrap ws = new ElkIriWrap(IRI.create(s));
				assertEquals(expected, Integer.signum(
						ws.compareTo(new ElkIriWrap(IRI.create(t)))));
				assertEquals(expected,
						Integer.signum(ws.compareTo(new ElkFullIri(t))));
				if (!s.equals(t)) {
					assertNotEquals(ws, new ElkIriWrap(IRI.create(t)));
				}
			}
		}
	}

}
