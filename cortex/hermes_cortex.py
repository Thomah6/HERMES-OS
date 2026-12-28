"""Cortex de routines HERMÈS — prototype LIF + STDP (bibliothèque standard).

Idée : les événements du téléphone (réveil, app ouverte, départ de la maison…)
sont encodés en spikes. Des neurones LIF (Leaky Integrate-and-Fire) intègrent
ces spikes avec une fuite temporelle, et la plasticité STDP renforce les
connexions dont le neurone pré décharge juste avant le neurone post.
Après répétition d'une routine, le réseau anticipe l'événement suivant avant
qu'il ne se produise — sur l'appareil, sans modèle de langage.

Échelle de temps : minutes (routines humaines), pas millisecondes.
"""

from __future__ import annotations

import math
from dataclasses import dataclass, field


@dataclass
class LIFNeuron:
    name: str
    tau: float = 30.0            # constante de fuite (minutes)
    threshold: float = 1.0
    v_rest: float = 0.0
    refractory: float = 2.0      # minutes après un spike
    v: float = field(default=0.0, init=False)
    last_spike: float = field(default=-math.inf, init=False)

    def decay(self, dt: float) -> None:
        """Fuite du potentiel vers le repos."""
        self.v = self.v_rest + (self.v - self.v_rest) * math.exp(-dt / self.tau)

    def inject(self, current: float) -> None:
        self.v += current

    def maybe_spike(self, t: float) -> bool:
        if self.v >= self.threshold and t - self.last_spike >= self.refractory:
            self.v = self.v_rest
            self.last_spike = t
            return True
        return False


@dataclass
class Synapse:
    pre: str
    post: str
    weight: float = 0.25


class Cortex:
    """Petit réseau à spikes avec apprentissage STDP et homéostasie."""

    def __init__(
        self,
        a_plus: float = 0.08,     # amplitude du renforcement
        a_minus: float = 0.05,    # amplitude de l'affaiblissement
        tau_plus: float = 20.0,   # fenêtre STDP (minutes)
        tau_minus: float = 20.0,
        w_max: float = 0.9,
        incoming_cap: float = 1.5,  # homéostasie : somme max des poids entrants
    ) -> None:
        self.neurons: dict[str, LIFNeuron] = {}
        self.synapses: list[Synapse] = []
        self.a_plus, self.a_minus = a_plus, a_minus
        self.tau_plus, self.tau_minus = tau_plus, tau_minus
        self.w_max, self.incoming_cap = w_max, incoming_cap
        self.t = 0.0

    def add_neuron(self, name: str, **kwargs) -> LIFNeuron:
        neuron = LIFNeuron(name=name, **kwargs)
        self.neurons[name] = neuron
        return neuron

    def connect(self, pre: str, post: str, weight: float = 0.25) -> Synapse:
        synapse = Synapse(pre=pre, post=post, weight=weight)
        self.synapses.append(synapse)
        return synapse

    def weight(self, pre: str, post: str) -> float:
        for s in self.synapses:
            if s.pre == pre and s.post == post:
                return s.weight
        raise KeyError(f"pas de synapse {pre} -> {post}")

    def step(self, dt: float, inputs: dict[str, float] | None = None) -> list[str]:
        """Avance le temps de dt minutes.

        inputs : courants externes injectés (un événement réel force son
        neurone avec un courant fort, ex. 1.2). Retourne les neurones qui
        ont déchargé pendant ce pas.
        """
        self.t += dt
        for neuron in self.neurons.values():
            neuron.decay(dt)
        for name, current in (inputs or {}).items():
            self.neurons[name].inject(current)

        spiked: list[str] = []
        # Propagation en cascade bornée : un spike peut en déclencher d'autres.
        for _ in range(len(self.neurons) + 1):
            newly = [n.name for n in self.neurons.values()
                     if n.name not in spiked and n.maybe_spike(self.t)]
            if not newly:
                break
            for name in newly:
                spiked.append(name)
                self._stdp_on_post_spike(name)
                for s in self.synapses:
                    if s.pre == name:
                        self._stdp_on_pre_spike(s)
                        self.neurons[s.post].inject(s.weight)
        self._homeostasis()
        return spiked

    def _stdp_on_post_spike(self, post: str) -> None:
        """Le post décharge : renforcer les pré qui ont déchargé juste avant."""
        for s in self.synapses:
            if s.post != post:
                continue
            dt = self.t - self.neurons[s.pre].last_spike
            if 0 < dt < 5 * self.tau_plus:
                s.weight = min(self.w_max,
                               s.weight + self.a_plus * math.exp(-dt / self.tau_plus))

    def _stdp_on_pre_spike(self, s: Synapse) -> None:
        """Le pré décharge après le post : cette connexion arrive trop tard."""
        dt = self.t - self.neurons[s.post].last_spike
        if 0 < dt < 5 * self.tau_minus:
            s.weight = max(0.0,
                           s.weight - self.a_minus * math.exp(-dt / self.tau_minus))

    def _homeostasis(self) -> None:
        """Normalise les poids entrants pour éviter saturation/effondrement."""
        by_post: dict[str, list[Synapse]] = {}
        for s in self.synapses:
            by_post.setdefault(s.post, []).append(s)
        for synapses in by_post.values():
            total = sum(s.weight for s in synapses)
            if total > self.incoming_cap:
                scale = self.incoming_cap / total
                for s in synapses:
                    s.weight *= scale


def routine_demo(days: int = 20) -> None:
    """Routine matinale répétée : réveil -> app météo -> départ de la maison.

    Le neurone `depart` est forcé par l'événement réel de départ. Après
    apprentissage, `reveil` + `meteo` suffisent à le faire décharger avant
    le départ : c'est l'anticipation.
    """
    cortex = Cortex()
    for name in ("reveil", "meteo", "depart"):
        cortex.add_neuron(name)
    cortex.connect("reveil", "depart")
    cortex.connect("meteo", "depart")

    force = 1.2  # courant d'un événement réel observé
    for day in range(1, days + 1):
        cortex.step(0, {"reveil": force})
        cortex.step(5, {"meteo": force})
        anticipated = "depart" in cortex.neurons and \
            cortex.neurons["depart"].last_spike == cortex.t
        cortex.step(12, {"depart": force})
        cortex.step(60 * 12)  # le reste de la journée : tout fuit, on repart
        if day in (1, 5, 10, 15, 20):
            print(f"jour {day:>2} | poids reveil->depart "
                  f"{cortex.weight('reveil', 'depart'):.2f} | "
                  f"meteo->depart {cortex.weight('meteo', 'depart'):.2f} | "
                  f"anticipation avant le départ : "
                  f"{'OUI' if anticipated else 'non'}")


if __name__ == "__main__":
    routine_demo()
