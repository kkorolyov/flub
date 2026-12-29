package dev.kkorolyov.flub.data

import spock.lang.Specification

class GraphSpec extends Specification {
	Graph<Object, Void> graph = new Graph<>()

	def "copies isolated nodes, weighted and unweighted edges, and self-loops"() {
		given:
		Graph<String, Integer> source = new Graph<>()
		source.put("alone")
		source.put("a", [b: 7])
		source.put("b", "c")
		source.put("c", [c: 3])

		when:
		def copy = new Graph<>(source)

		then:
		(copy.getValues() as Set) == ["alone", "a", "b", "c"] as Set
		!copy.isConnected("alone")
		!copy.get("a").is(source.get("a"))
		copy.get("a").getOutboundRelations().first().getNode().is(copy.get("b"))
		copy.get("a").getOutboundRelations().first().getEdge() == 7
		copy.get("b").getInboundRelations().first().getEdge() == 7
		copy.get("b").getOutboundRelations().first().getEdge() == null
		copy.getInbounds("c") == ["b", "c"] as Set
		copy.getOutbounds("c") == ["c"] as Set
	}

	def "changes to either graph leave the other graph intact"() {
		given:
		graph.putUndirected(0, 1)
		def copy = new Graph<>(graph)

		when:
		copy.sever(0, 1)

		then:
		graph.getOutbounds(0) == [1] as Set
		copy.getOutbounds(0) == [] as Set
		copy.getOutbounds(1) == [0] as Set

		when:
		graph.remove(0)

		then:
		copy.contains(0)
		copy.getInbounds(0) == [1] as Set
	}

	def "does not contain non-existent node"() {
		expect:
		!graph.contains("")
	}
	def "adds node"() {
		when:
		graph.put(0)

		then:
		graph.contains(0)
		graph.getOutbounds(0) == [] as Set
		graph.getInbounds(0) == [] as Set
	}

	def "removes node"() {
		graph.putUndirected(0, 1)

		when:
		graph.remove(0)

		then:
		!graph.contains(0)
		graph.contains(1)

		graph.getOutbounds(1) == [] as Set
		graph.getInbounds(1) == [] as Set
	}

	def "adds directed edge"() {
		when:
		graph.put(0, 1)

		then:
		graph.isConnected(0)
		graph.outDegree(0) == 1
		graph.inDegree(0) == 0
		graph.getOutbounds(0) == [1] as Set
		graph.getInbounds(0) == [] as Set

		graph.isConnected(1)
		graph.outDegree(1) == 0
		graph.inDegree(1) == 1
		graph.getOutbounds(1) == [] as Set
		graph.getInbounds(1) == [0] as Set
	}
	def "adds undirected edge"() {
		when:
		graph.putUndirected(0, 1)

		then:
		graph.isConnected(0)
		graph.outDegree(0) == 1
		graph.inDegree(0) == 1
		graph.getOutbounds(0) == [1] as Set
		graph.getInbounds(0) == [1] as Set

		graph.isConnected(1)
		graph.outDegree(1) == 1
		graph.inDegree(1) == 1
		graph.getOutbounds(1) == [0] as Set
		graph.getInbounds(1) == [0] as Set
	}

	def "severs directed edge"() {
		graph.putUndirected(0, 1)

		when:
		graph.sever(0, 1)

		then:
		graph.isConnected(0)
		graph.outDegree(0) == 0
		graph.inDegree(0) == 1
		graph.getOutbounds(0) == [] as Set
		graph.getInbounds(0) == [1] as Set

		graph.isConnected(0)
		graph.outDegree(1) == 1
		graph.inDegree(1) == 0
		graph.getOutbounds(1) == [0] as Set
		graph.getInbounds(1) == [] as Set
	}
	def "severs undirected edge"() {
		graph.putUndirected(0, 1)

		when:
		graph.severUndirected(0, 1)

		then:
		!graph.isConnected(0)
		graph.outDegree(0) == 0
		graph.inDegree(0) == 0
		graph.getOutbounds(0) == [] as Set
		graph.getInbounds(0) == [] as Set

		!graph.isConnected(1)
		graph.outDegree(1) == 0
		graph.inDegree(1) == 0
		graph.getOutbounds(1) == [] as Set
		graph.getInbounds(1) == [] as Set
	}
}
