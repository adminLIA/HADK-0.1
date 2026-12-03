# Python module of the JaCaMo project (INGENIASComponent mathlib_py): it
# implements the internal actions mathlib.* (InternalApplication mathlib).
# Each one is a function with its input arguments that returns the value of
# its output argument: mathlib.square(X, Q) runs square(X) and Q is the result.


def square(x):
    """Internal action mathlib.square(X, Q): Q is X * X."""
    return x * x
