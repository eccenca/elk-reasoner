/*-
 * #%L
 * ELK Reasoner Core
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
package org.semanticweb.elk.reasoner.saturation.rules.factories;

import org.semanticweb.elk.reasoner.saturation.SaturationStateWriter;
import org.semanticweb.elk.reasoner.saturation.SaturationStateWriterWrap;
import org.semanticweb.elk.reasoner.saturation.context.Context;
import org.semanticweb.elk.reasoner.saturation.inferences.BackwardLinkComposition;
import org.semanticweb.elk.reasoner.saturation.inferences.ClassInference;
import org.semanticweb.elk.reasoner.saturation.inferences.ForwardLinkComposition;
import org.semanticweb.elk.reasoner.saturation.rules.backwardlinks.BackwardLinkChainFromBackwardLinkRule;

/**
 * A {@link SaturationStateWriter} that does not produce
 * {@link BackwardLinkComposition}s and {@link ForwardLinkComposition}s whose
 * link is already stored in the destination context. With transitive properties and property chains,
 * most composed links are derived again and again through
 * intermediate contexts; inserting them would fail, but only after queuing
 * them in the destination context and activating it. To be used only for
 * adding conclusions.
 * 
 * @param <C>
 *            the type of contexts written to
 */
public class KnownLinkSkippingWriter<C extends Context>
		extends SaturationStateWriterWrap<C> {

	public KnownLinkSkippingWriter(
			SaturationStateWriter<? extends C> mainWriter) {
		super(mainWriter);
	}

	@Override
	public void produce(ClassInference inference) {
		if (inference instanceof BackwardLinkComposition) {
			BackwardLinkComposition composition = (BackwardLinkComposition) inference;
			Context destination = getSaturationState()
					.getContext(composition.getDestination());
			if (destination != null && destination.storesBackwardLink(
					composition.getConclusionRelation(),
					composition.getConclusionSource())) {
				return;
			}
		} else if (inference instanceof ForwardLinkComposition) {
			ForwardLinkComposition composition = (ForwardLinkComposition) inference;
			Context destination = getSaturationState()
					.getContext(composition.getDestination());
			if (destination != null && BackwardLinkChainFromBackwardLinkRule
					.storesForwardLink(destination, composition.getChain(),
							composition.getTarget())) {
				return;
			}
		}
		super.produce(inference);
	}

}
