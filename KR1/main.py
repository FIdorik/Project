"""Application entry point."""
import sys
from hello import Hello


if __name__ == "__main__":
    Hello.print_hello_world(sys.stdout)
