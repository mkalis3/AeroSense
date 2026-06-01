package com.aerosense.application;

public interface ObjectMessageService extends SearchingObjectService {
    ObjectBoundary sendMessage(ObjectBoundary object);
}
