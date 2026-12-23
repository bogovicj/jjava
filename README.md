[![build test](https://github.com/dflib/jjava/workflows/build%20test/badge.svg)](https://github.com/dflib/jjava/actions)
# JJava

DFLib JJava is a Java kernel for [Jupyter](http://jupyter.org/) maintained by the [DFLib.org](https://dflib.org) community. 
The kernel executes code via the JShell tool. Some of the additional commands are supported via a syntax similar to IPython magics. 

_JJava is an evolution of the earlier [IJava kernel](https://github.com/SpencerPark/IJava), that is no longer maintained by its authors._

## Requirements

1.  Java 11 or newer
2.  Python and a Jupyter-like environment to use the kernel in.

## Installation

_More detailed instructions are available in the [documentation](https://dflib.org/jjava/docs/1.x/#_installation)._

1.  Download the latest release from the [releases tab](https://github.com/dflib/jjava/releases).
2.  Unzip it into a temporary location.
3.  Run the `jupyter kernelspec install path/to/downloaded/folder --user --name=java`

### Kernel for Apache Spark

The build also produces `jjava-<version>-kernelspec-spark.zip`. It is the same kernel, with a `kernel.json` that passes
the JVM flags Spark needs on Java 17+ (in `JJAVA_JVM_OPTS`) and the display name "Java (jjava, Spark)". Install it
next to the default kernel, under its own name:

```bash
unzip jjava-distro/target/jjava-*-kernelspec-spark.zip -d jjava-spark-kernelspec
jupyter kernelspec install jjava-spark-kernelspec --user --name=jjava-spark
```

To run notebook code on a Spark cluster whose executors are separate JVMs, also call `%classOutputDir` and set
`spark.repl.class.outputDir` to `System.getProperty("jjava.class.output.dir")`.

## Project Links

* [Website](https://dflib.org/)
* [Documentation](https://dflib.org/jjava/docs/1.x/)
* [Discussions and Support Forum](https://github.com/dflib/jjava/discussions)
* [Bug reports and feature requests](https://github.com/dflib/jjava/issues)

