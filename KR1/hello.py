"""Public interface for writing a greeting to a text stream."""
from typing import TextIO
from hello_impl import write_hello


class Hello:
    @staticmethod
    def print_hello_world(stream: TextIO) -> None:
        write_hello(stream)
