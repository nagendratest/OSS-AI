package com.example.provisioning.service;

import com.example.provisioning.domain.ServiceOrder;

public interface NlpOrderInterpreter {

    ServiceOrder interpret(String naturalLanguageOrder);
}
