/*
 * #%L
 * ELK Reasoner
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
package org.semanticweb.elk.reasoner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.Test;
import org.semanticweb.elk.exceptions.ElkException;
import org.semanticweb.elk.owl.interfaces.ElkClass;
import org.semanticweb.elk.owl.interfaces.ElkObject;
import org.semanticweb.elk.owl.iris.ElkFullIri;
import org.semanticweb.elk.owl.managers.ElkObjectEntityRecyclingFactory;
import org.semanticweb.elk.reasoner.completeness.TestIncompleteness;
import org.semanticweb.elk.reasoner.taxonomy.model.Node;

/**
 * A class equivalent to the nominal of an individual is a direct type of the
 * individual.
 */
public class NominalTypesTest {

	final ElkObject.Factory objectFactory = new ElkObjectEntityRecyclingFactory();

	Set<? extends Node<ElkClass>> getDirectTypes(String ontology,
			String individual) throws ElkException, InterruptedException {
		Reasoner reasoner = TestReasonerUtils.createTestReasoner(
				new ByteArrayInputStream(("Prefix(:=<http://example.org/>)\n"
						+ "Prefix(owl:=<http://www.w3.org/2002/07/owl#>)\n"
						+ "Ontology(\n" + ontology + "\n)")
								.getBytes(StandardCharsets.UTF_8)));
		try {
			return TestIncompleteness.getValue(reasoner.getTypes(
					objectFactory.getNamedIndividual(
							new ElkFullIri("http://example.org/" + individual)),
					true));
		} finally {
			reasoner.shutdown();
		}
	}

	@Test
	public void testClassEquivalentToNominal() throws ElkException, InterruptedException {
		Set<? extends Node<ElkClass>> types = getDirectTypes(
				"EquivalentClasses(:C ObjectOneOf(:a)) SubClassOf(:C :D)", "a");
		assertEquals(1, types.size());
		assertTrue(types.iterator().next().contains(
				objectFactory.getClass(new ElkFullIri("http://example.org/C"))));
	}

	@Test
	public void testThingEquivalentToNominal() throws ElkException, InterruptedException {
		Set<? extends Node<ElkClass>> types = getDirectTypes(
				"SubClassOf(owl:Thing ObjectOneOf(:a))", "a");
		assertEquals(1, types.size());
		assertTrue(types.iterator().next()
				.contains(objectFactory.getOwlThing()));
	}
}
