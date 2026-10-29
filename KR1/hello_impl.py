"""Implementation of the greeting operation."""
from typing import TextIO


def write_hello(stream: TextIO) -> None:
    stream.write("Hello, World!\n")
