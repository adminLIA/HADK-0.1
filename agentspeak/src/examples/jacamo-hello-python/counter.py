# Python module of the JaCaMo project (INGENIASComponent counter_py): it
# implements the operations of the artifact counter (EnvironmentApplication
# Counter), whose class src/env/tools/Counter.java calls these functions.
#
# Each operation of the model is a function with its input parameters that
# returns the value of its output parameter (slots of Type out). The module
# variables are the state of the artifact, and jacamo_api.update(name, value)
# updates its observable properties (beliefs of the agents that focus on it).

import jacamo_api

count = 0


def init():
    """Called when the artifact is created."""
    jacamo_api.update("count", count)


def inc():
    """Operation inc: adds 1 to the counter."""
    global count
    count += 1
    jacamo_api.update("count", count)


def add(x):
    """Operation add(X, Sum): adds X to the counter and returns its new value."""
    global count
    count += x
    jacamo_api.update("count", count)
    return count
