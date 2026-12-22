"""Exercise the exact excluded Netty handler, including decreasing jitter FIFO."""
from pathlib import Path
import argparse, json, os, subprocess, tempfile, unittest
from fixture_inputs import pinned_download

ROOT=Path(__file__).resolve().parents[2]


# Exact Netty classpath of the 1.20.1 Fabric probe that owns this fixture.
NETTY_4_1_82 = {
    'buffer': '5e04ffbe47398028fff4c92974973a950283fb243a81d117b8b93705a31d18c62fd29937a7c95a9f77d5caa7ba73b3f8be0226a89e83c09dd0a2b11e3c8f3782',
    'common': 'dd3bf3d7481b9047cef0b11eb38be925623d2322ebfdd5bb74e5d69818301280d65848fd78d114f9f9f49bd9ea765f5ff840eab11ec9d6885699838f1017429d',
    'resolver': 'ccd9aa1b9fd5a3683140f80b9c2c354d6a21b2a0e62eb0414ca2fe51fe550d3502d6d506375a1af19b3c82acb810e5492938d81ad4ba67f760c63c07ae395a5a',
    'transport': 'd8ea740600013adbc419252a3c30f288da8015a47b345cb929d20cdeb5eb33e846dca9b738e59c31e97bd8dbde2e7c0eb7690f16d16d7c160736bb46e9de87d3',
}


def exercise(folder):
    snippet=Path(__file__).with_name('latency_fixture.java.inc').read_text()
    start=snippet.index('    static final class QaPacketDelay')
    end=snippet.index('    static void qaNetworkDelay',start)
    handler=snippet[start:end]
    source='''public class QaLatencySelfTest {
HANDLER
public static void main(String[] args){
 var delay=new QaPacketDelay();delay.millis=75;delay.jitter=25;
 var channel=new io.netty.channel.embedded.EmbeddedChannel(delay);
 channel.freezeTime();
 var a=channel.newPromise();var b=channel.newPromise();var c=channel.newPromise();var d=channel.newPromise();
 channel.pipeline().writeAndFlush("a",a);channel.pipeline().writeAndFlush("b",b);channel.pipeline().writeAndFlush("c",c);channel.pipeline().writeAndFlush("d",d);
 if(channel.readOutbound()!=null||delay.pending.get()!=4)throw new AssertionError("packet escaped before delay");
 channel.advanceTimeBy(200,java.util.concurrent.TimeUnit.MILLISECONDS);channel.runScheduledPendingTasks();
 for(String expected:new String[]{"a","b","c","d"})if(!expected.equals(channel.readOutbound()))throw new AssertionError("packet reordered at jitter decrease");
 if(channel.readOutbound()!=null||delay.pending.get()!=0||!a.isSuccess()||!b.isSuccess()||!c.isSuccess()||!d.isSuccess())throw new AssertionError("delivery promises/counts changed");
 delay.millis=0;delay.jitter=0;channel.writeOutbound("immediate");
 if(!"immediate".equals(channel.readOutbound())||delay.pending.get()!=0)throw new AssertionError("zero delay path changed");
 channel.finishAndReleaseAll();System.out.println("FIFO, delayed delivery, native promises, pending counters and zero-delay path passed");
}}
'''.replace('HANDLER',handler)
    netty = os.pathsep.join(str(pinned_download(
        f'https://repo.maven.apache.org/maven2/io/netty/netty-{module}/4.1.82.Final/netty-{module}-4.1.82.Final.jar', digest))
        for module, digest in NETTY_4_1_82.items())
    path=folder/'QaLatencySelfTest.java';path.write_text(source)
    subprocess.run(['javac','--release','17','-cp',netty,'-d',str(folder),str(path)],check=True,timeout=60)
    run=subprocess.run(['java','-cp',str(folder)+os.pathsep+netty,'QaLatencySelfTest'],capture_output=True,text=True,timeout=60)
    (folder/'stdout.log').write_text(run.stdout);(folder/'stderr.log').write_text(run.stderr)
    if run.returncode:print(run.stderr)
    run.check_returncode()
    (folder/'result.json').write_text(json.dumps({'passed':True,'scope':'Actual QA Netty handler in EmbeddedChannel; does not count as a Minecraft functional pass.','checks':5},indent=2)+'\n')
    print(run.stdout.strip())


class LatencyFixtureTest(unittest.TestCase):
    def test_native_delivery_promises_and_fifo_under_decreasing_jitter(self):
        with tempfile.TemporaryDirectory() as folder:
            exercise(Path(folder))
            result = json.loads((Path(folder) / 'result.json').read_text())
            self.assertIs(result['passed'], True)
            self.assertEqual(result['checks'], 5)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--run', required=True)
    folder = ROOT / 'build/ae2-click-investigation' / parser.parse_args().run
    folder.mkdir(parents=True, exist_ok=False)
    exercise(folder)
