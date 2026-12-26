"""Training Dummy without a Curios install."""
from . import trainingdummy

PROFILES = ("26.1.2",)
FRAMES = trainingdummy.FRAMES
CHECKS = trainingdummy.CHECKS


def stage(version, destination):
    return trainingdummy.stage(version, destination, curios=False)
