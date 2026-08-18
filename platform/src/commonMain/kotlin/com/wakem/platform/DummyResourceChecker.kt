package com.wakem.platform

class DummyResourceChecker : SystemResourceChecker {
    override fun checkResources(): SystemResources {
        return SystemResources(0.0, 0, 0)
    }
}
