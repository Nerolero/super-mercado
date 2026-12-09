package br.edu.cesar.supermercado.dominio.rastreabilidade;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

// failIfNoTests = false: o módulo pode ainda não ter .feature.
@Suite(failIfNoTests = false)
@IncludeEngines("cucumber")
@SelectPackages("br.edu.cesar.supermercado.dominio.rastreabilidade")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "br.edu.cesar.supermercado.dominio.rastreabilidade")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
public class RunCucumberTest {}
