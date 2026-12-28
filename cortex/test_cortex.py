"""Tests du cortex de routines. Lancer : python3 -m unittest cortex/test_cortex.py"""

import math
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hermes_cortex import Cortex, LIFNeuron  # noqa: E402


class TestLIF(unittest.TestCase):
    def test_leak_decays_subthreshold_potential(self):
        neuron = LIFNeuron(name="n", tau=10.0)
        neuron.inject(0.8)
        neuron.decay(10.0)
        self.assertAlmostEqual(neuron.v, 0.8 * math.exp(-1), places=6)
        self.assertFalse(neuron.maybe_spike(t=10.0))

    def test_threshold_spike_and_reset(self):
        neuron = LIFNeuron(name="n", threshold=1.0)
        neuron.inject(1.2)
        self.assertTrue(neuron.maybe_spike(t=0.0))
        self.assertEqual(neuron.v, neuron.v_rest)

    def test_temporal_coincidence(self):
        # Deux entrées rapprochées déchargent, espacées elles fuient.
        close = Cortex()
        close.add_neuron("a"); close.add_neuron("b"); close.add_neuron("out")
        close.connect("a", "out", weight=0.6)
        close.connect("b", "out", weight=0.6)
        close.step(0, {"a": 1.2})
        spiked = close.step(1, {"b": 1.2})
        self.assertIn("out", spiked)

        far = Cortex()
        far.add_neuron("a"); far.add_neuron("b"); far.add_neuron("out")
        far.connect("a", "out", weight=0.6)
        far.connect("b", "out", weight=0.6)
        far.step(0, {"a": 1.2})
        spiked = far.step(120, {"b": 1.2})
        self.assertNotIn("out", spiked)


class TestSTDP(unittest.TestCase):
    def test_pre_before_post_strengthens(self):
        cortex = Cortex()
        cortex.add_neuron("pre"); cortex.add_neuron("post")
        cortex.connect("pre", "post", weight=0.3)
        cortex.step(0, {"pre": 1.2})
        cortex.step(5, {"post": 1.2})
        self.assertGreater(cortex.weight("pre", "post"), 0.3)

    def test_post_before_pre_weakens(self):
        cortex = Cortex()
        cortex.add_neuron("pre"); cortex.add_neuron("post")
        cortex.connect("pre", "post", weight=0.3)
        cortex.step(0, {"post": 1.2})
        cortex.step(5, {"pre": 1.2})
        self.assertLess(cortex.weight("pre", "post"), 0.3)

    def test_weights_stay_bounded(self):
        cortex = Cortex()
        cortex.add_neuron("pre"); cortex.add_neuron("post")
        cortex.connect("pre", "post", weight=0.3)
        for _ in range(200):
            cortex.step(0, {"pre": 1.2})
            cortex.step(1, {"post": 1.2})
            cortex.step(60)
        self.assertLessEqual(cortex.weight("pre", "post"), cortex.w_max)
        self.assertGreaterEqual(cortex.weight("pre", "post"), 0.0)


class TestRoutineAnticipation(unittest.TestCase):
    def test_network_learns_to_anticipate(self):
        cortex = Cortex()
        for name in ("reveil", "meteo", "depart"):
            cortex.add_neuron(name)
        cortex.connect("reveil", "depart")
        cortex.connect("meteo", "depart")
        force = 1.2

        anticipated_day = None
        for day in range(1, 31):
            cortex.step(0, {"reveil": force})
            cortex.step(5, {"meteo": force})
            if cortex.neurons["depart"].last_spike == cortex.t:
                anticipated_day = day
                break
            cortex.step(12, {"depart": force})
            cortex.step(60 * 12)

        self.assertIsNotNone(anticipated_day,
                             "le réseau doit finir par anticiper le départ")
        self.assertGreater(cortex.weight("meteo", "depart"),
                           cortex.weight("reveil", "depart"))


if __name__ == "__main__":
    unittest.main()
