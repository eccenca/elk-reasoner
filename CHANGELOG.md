# Changelog

Changes of this fork of [ELK](https://github.com/liveontologies/elk-reasoner), relative to its `main` branch at cc5567878 (after the 0.6.0 release). The changes of upstream ELK are in `elk-distribution-parent/elk-distribution-resources/src/changes/changes.xml` and the commit history.

The format is based on [Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

## [0.6.1-eccenca.1] 2026-12-01

### Changed

- Updated libraries: OWLAPI 5.5.1, SLF4J 2.0.20, Logback 1.6.8, Guava 33.8.0-jre, Protégé 5.6.6 (for the plug-in), and the build plugins. ELK now needs Java 11 or later (OWLAPI 5.5 and Logback 1.4 and later need it), and building it needs Maven 3.9 or later.
- Realization is faster with many equivalent classes above an individual: finding the direct types compared each superclass with every equivalent one found before, n^2/2 comparisons per individual for n equivalent classes. One `EquivalentClasses` axiom of 8,000 classes with 100 individuals took 59 seconds to realize, now 0.16 seconds. The results are the same.
- Loading an ontology through the OWL API is faster: ELK hashes and compares the IRI of a class each time the class occurs in an axiom, and each time got a new IRI string, which the OWL API builds from two parts. It now uses the hash codes of the two parts and compares the OWL API IRIs, and converts results back without parsing the IRI string again. Classifying ORE 2015 ontologies with 900,000 and 2 million axioms takes 7 to 9% less time.
- Classification is faster with transitive properties and property chains: a link from one class to another was composed again through every class between them, and each time queued in its destination and activated it, before inserting it failed. On ORE 2015 ore_ont_1194 (FMA and UBERON), 98% of the 1.9 billion composed links were already there. A composed link that its destination already has is now dropped when it is produced. ore_ont_1194 takes 44 instead of 158 seconds, ore_ont_16744 and ore_ont_8737 17 instead of 30, and the 315 ontologies of the ORE 2015 classification track 345 instead of 537 seconds in all. The results are the same.

### Fixed

- A class equivalent to an individual (to its nominal) wasn't a type of the individual: the transitive reduction reports such classes as equivalent, not as subsumers, and realization only used the subsumers. With `EquivalentClasses(:C ObjectOneOf(:a))` and `:C SubClassOf :D`, the direct type of `a` was `D` instead of `C`. With `owl:Thing` equivalent to the individual (`SubClassOf(owl:Thing ObjectOneOf(:a))`), the individual got no type at all, and realization failed with "InstanceTaxonomyComputation did not add all individuals to the taxonomy!". On 2,000 random OWL 2 EL ontologies with nominals, 28 failed so; with the fix, none fails, and 83 more give the same results as HermiT. In 0.6.0 already.
- All sub- or superclasses of a class expression that isn't a named class (`getSubClasses(expression, false)`, `getSuperClasses(expression, false)`) left out the direct ones: with `:A SubClassOf (:r some :B)`, `:A1 SubClassOf :A` and `(:r some :B) SubClassOf :S`, the subclasses of `:r some :B` were `A1` and `owl:Nothing` without `A`, and its superclasses `owl:Thing` without `S` ([#70](https://github.com/liveontologies/elk-reasoner/issues/70)). In 0.6.0 already.
