# Copied by the IDK (AgentSpeak profile) into every JaCaMo project with Python
# code, and rewritten every time the code is generated: do not edit it.
"""What the Python code of a CArtAgO artifact can ask to its artifact.

    import jacamo_api

    def inc():
        global count
        count += 1
        jacamo_api.update("count", count)     # observable property count(N)
        if count == 10:
            jacamo_api.signal("ten")          # signal +ten for the agents

The requests are done when the function ends; if it raises an exception, the
operation fails and they are not done. In the internal actions they have no
effect: they have no artifact.
"""

_events = []


def update(name, *values):
    """Updates the observable property name(values...) of the artifact; it is
    defined if the artifact does not have it yet."""
    _events.append({"type": "update", "name": name, "values": list(values)})


def signal(name, *values):
    """Sends the signal name(values...) to the agents that focus on the artifact."""
    _events.append({"type": "signal", "name": name, "values": list(values)})
