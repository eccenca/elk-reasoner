# Changelog

Changes of this fork of [ELK](https://github.com/liveontologies/elk-reasoner), relative to its `main` branch at cc5567878 (after the 0.6.0 release). The changes of upstream ELK are in `elk-distribution-parent/elk-distribution-resources/src/changes/changes.xml` and the commit history.

The format is based on [Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

### Fixed

- A class equivalent to an individual (to its nominal) wasn't a type of the individual: the transitive reduction reports such classes as equivalent, not as subsumers, and realization only used the subsumers. With `EquivalentClasses(:C ObjectOneOf(:a))` and `:C SubClassOf :D`, the direct type of `a` was `D` instead of `C`. With `owl:Thing` equivalent to the individual (`SubClassOf(owl:Thing ObjectOneOf(:a))`), the individual got no type at all, and realization failed with "InstanceTaxonomyComputation did not add all individuals to the taxonomy!". On 2,000 random OWL 2 EL ontologies with nominals, 28 failed so; with the fix, none fails, and 83 more give the same results as HermiT. In 0.6.0 already.
- All sub- or superclasses of a class expression that isn't a named class (`getSubClasses(expression, false)`, `getSuperClasses(expression, false)`) left out the direct ones: with `:A SubClassOf (:r some :B)`, `:A1 SubClassOf :A` and `(:r some :B) SubClassOf :S`, the subclasses of `:r some :B` were `A1` and `owl:Nothing` without `A`, and its superclasses `owl:Thing` without `S` ([#70](https://github.com/liveontologies/elk-reasoner/issues/70)). In 0.6.0 already.
