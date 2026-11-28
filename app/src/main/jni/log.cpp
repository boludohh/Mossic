#include "log.h"

#include <stdlib.h>

void die(const char *msg)
{
    // In Mossic, die() logs the error but does NOT kill the process.
    // This allows the service to recover instead of crashing the entire app.
    ALOGE("FATAL: %s", msg);
    // exit(1) removed
}