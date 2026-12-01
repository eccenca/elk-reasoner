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

import org.semanticweb.elk.owl.iris.ElkFullIri;
import org.semanticweb.elk.owl.iris.ElkIri;
import org.semanticweb.owlapi.model.IRI;

/**
 * An {@link ElkFullIri} for an OWL API {@link IRI}. The OWL API builds the
 * IRI string from its namespace and remainder each time it is asked for it, so
 * the hash code is computed from the hash codes of the two parts, which the
 * strings keep, and two such IRIs are compared by their parts; the string is
 * built only when it is needed.
 */
public class ElkIriWrap extends ElkFullIri {

	private final IRI owlIri_;

	private String iriString_ = null;

	public ElkIriWrap(IRI owlIri) {
		super(hashCode(owlIri.getNamespace(), remainder(owlIri)));
		this.owlIri_ = owlIri;
	}

	/**
	 * @return the remainder of the IRI, or the empty string; unlike
	 *         {@link IRI#getRemainder()}, whose type differs between OWL API
	 *         4 (which Protege uses) and 5, {@link IRI#getFragment()} returns it
	 *         as a string in both
	 */
	@SuppressWarnings("deprecation")
	private static String remainder(IRI owlIri) {
		String remainder = owlIri.getFragment();
		return remainder == null ? "" : remainder;
	}

	public IRI getOwlIri() {
		return owlIri_;
	}

	/**
	 * @return the hash code of {@code namespace + remainder}, as
	 *         {@link String#hashCode()} computes it
	 */
	static int hashCode(String namespace, String remainder) {
		int factor = 1, base = 31;
		for (int n = remainder.length(); n > 0; n >>= 1) {
			if ((n & 1) != 0) {
				factor *= base;
			}
			base *= base;
		}
		return namespace.hashCode() * factor + remainder.hashCode();
	}

	@Override
	public String getFullIriAsString() {
		String result = iriString_;
		if (result == null) {
			result = owlIri_.toString();
			iriString_ = result;
		}
		return result;
	}

	@Override
	public int compareTo(ElkIri arg) {
		if (arg instanceof ElkIriWrap
				&& owlIri_.equals(((ElkIriWrap) arg).owlIri_)) {
			return 0;
		}
		return super.compareTo(arg);
	}

}
