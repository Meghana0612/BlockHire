package com.blockhire.backend.blockchain.contract;

import io.reactivex.Flowable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.DynamicArray;
import org.web3j.abi.datatypes.DynamicStruct;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.BaseEventResponse;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * <p>Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/command_line.html">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator in the 
 * <a href="https://github.com/LFDT-web3j/web3j/tree/main/codegen">codegen module</a> to update.
 *
 * <p>Generated with web3j version 4.14.0.
 */
@SuppressWarnings("rawtypes")
public class BlockHire extends Contract {
    public static final String BINARY = "0x6080604052348015600e575f5ffd5b50335f5f6101000a81548173ffffffffffffffffffffffffffffffffffffffff021916908373ffffffffffffffffffffffffffffffffffffffff160217905550611b178061005b5f395ff3fe608060405234801561000f575f5ffd5b5060043610610086575f3560e01c8063b4e7f14711610059578063b4e7f1471461014a578063c503ff6c1461017a578063dc452f44146101aa578063f851a440146101da57610086565b806307f98b141461008a5780631ad18723146100ba578063977d5be3146100ea5780639a12bd861461011a575b5f5ffd5b6100a4600480360381019061009f9190610e50565b6101f8565b6040516100b1919061106e565b60405180910390f35b6100d460048036038101906100cf91906111ba565b6103ed565b6040516100e1919061128c565b60405180910390f35b61010460048036038101906100ff91906112a5565b61062d565b604051610111919061128c565b60405180910390f35b610134600480360381019061012f91906112a5565b61080b565b604051610141919061128c565b60405180910390f35b610164600480360381019061015f9190610e50565b610b29565b604051610171919061133c565b60405180910390f35b610194600480360381019061018f9190610e50565b610b46565b6040516101a1919061133c565b60405180910390f35b6101c460048036038101906101bf9190610e50565b610b63565b6040516101d191906114a4565b60405180910390f35b6101e2610de8565b6040516101ef91906114d3565b60405180910390f35b606060025f8381526020019081526020015f20805480602002602001604051908101604052809291908181526020015f905b828210156103e2578382905f5260205f2090600502016040518060a00160405290815f820154815260200160018201805461026490611519565b80601f016020809104026020016040519081016040528092919081815260200182805461029090611519565b80156102db5780601f106102b2576101008083540402835291602001916102db565b820191905f5260205f20905b8154815290600101906020018083116102be57829003601f168201915b505050505081526020016002820180546102f490611519565b80601f016020809104026020016040519081016040528092919081815260200182805461032090611519565b801561036b5780601f106103425761010080835404028352916020019161036b565b820191905f5260205f20905b81548152906001019060200180831161034e57829003601f168201915b5050505050815260200160038201548152602001600482015f9054906101000a900473ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff16815250508152602001906001019061022a565b505050509050919050565b5f5f8511610430576040517f08c379a0000000000000000000000000000000000000000000000000000000008152600401610427906115a3565b60405180910390fd5b5f845111610473576040517f08c379a000000000000000000000000000000000000000000000000000000000815260040161046a9061160b565b60405180910390fd5b5f8351116104b6576040517f08c379a00000000000000000000000000000000000000000000000000000000081526004016104ad90611673565b60405180910390fd5b60015f8681526020019081526020015f206040518060c001604052808781526020018681526020018581526020018481526020014281526020013373ffffffffffffffffffffffffffffffffffffffff16815250908060018154018082558091505060019003905f5260205f2090600602015f909190919091505f820151815f0155602082015181600101908161054d9190611842565b5060408201518160020190816105639190611842565b5060608201518160030190816105799190611842565b506080820151816004015560a0820151816005015f6101000a81548173ffffffffffffffffffffffffffffffffffffffff021916908373ffffffffffffffffffffffffffffffffffffffff16021790555050503373ffffffffffffffffffffffffffffffffffffffff16857f25cf8171d7faa33eac1b097490888b5dab64858423a2a2e3ed1068dd2d850d45868686426040516106199493929190611949565b60405180910390a360019050949350505050565b5f5f8411610670576040517f08c379a0000000000000000000000000000000000000000000000000000000008152600401610667906119eb565b60405180910390fd5b5f8351116106b3576040517f08c379a00000000000000000000000000000000000000000000000000000000081526004016106aa90611a53565b60405180910390fd5b60025f8581526020019081526020015f206040518060a001604052808681526020018581526020018481526020014281526020013373ffffffffffffffffffffffffffffffffffffffff16815250908060018154018082558091505060019003905f5260205f2090600502015f909190919091505f820151815f015560208201518160010190816107449190611842565b50604082015181600201908161075a9190611842565b50606082015181600301556080820151816004015f6101000a81548173ffffffffffffffffffffffffffffffffffffffff021916908373ffffffffffffffffffffffffffffffffffffffff16021790555050503373ffffffffffffffffffffffffffffffffffffffff16847f79fd1aa60728ffbcaf1b831d4876ded0fe0047cd517050c9037f65af4ac30d1e8585426040516107f893929190611a71565b60405180910390a3600190509392505050565b5f5f60015f8681526020019081526020015f20805480602002602001604051908101604052809291908181526020015f905b82821015610a85578382905f5260205f2090600602016040518060c00160405290815f820154815260200160018201805461087790611519565b80601f01602080910402602001604051908101604052809291908181526020018280546108a390611519565b80156108ee5780601f106108c5576101008083540402835291602001916108ee565b820191905f5260205f20905b8154815290600101906020018083116108d157829003601f168201915b5050505050815260200160028201805461090790611519565b80601f016020809104026020016040519081016040528092919081815260200182805461093390611519565b801561097e5780601f106109555761010080835404028352916020019161097e565b820191905f5260205f20905b81548152906001019060200180831161096157829003601f168201915b5050505050815260200160038201805461099790611519565b80601f01602080910402602001604051908101604052809291908181526020018280546109c390611519565b8015610a0e5780601f106109e557610100808354040283529160200191610a0e565b820191905f5260205f20905b8154815290600101906020018083116109f157829003601f168201915b5050505050815260200160048201548152602001600582015f9054906101000a900473ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff16815250508152602001906001019061083d565b5050505090505f5f90505b8151811015610b1c578480519060200120828281518110610ab457610ab3611ab4565b5b60200260200101516020015180519060200120148015610aff57508380519060200120828281518110610aea57610ae9611ab4565b5b60200260200101516040015180519060200120145b15610b0f57600192505050610b22565b8080600101915050610a90565b505f9150505b9392505050565b5f60025f8381526020019081526020015f20805490509050919050565b5f60015f8381526020019081526020015f20805490509050919050565b606060015f8381526020019081526020015f20805480602002602001604051908101604052809291908181526020015f905b82821015610ddd578382905f5260205f2090600602016040518060c00160405290815f8201548152602001600182018054610bcf90611519565b80601f0160208091040260200160405190810160405280929190818152602001828054610bfb90611519565b8015610c465780601f10610c1d57610100808354040283529160200191610c46565b820191905f5260205f20905b815481529060010190602001808311610c2957829003601f168201915b50505050508152602001600282018054610c5f90611519565b80601f0160208091040260200160405190810160405280929190818152602001828054610c8b90611519565b8015610cd65780601f10610cad57610100808354040283529160200191610cd6565b820191905f5260205f20905b815481529060010190602001808311610cb957829003601f168201915b50505050508152602001600382018054610cef90611519565b80601f0160208091040260200160405190810160405280929190818152602001828054610d1b90611519565b8015610d665780601f10610d3d57610100808354040283529160200191610d66565b820191905f5260205f20905b815481529060010190602001808311610d4957829003601f168201915b5050505050815260200160048201548152602001600582015f9054906101000a900473ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff168152505081526020019060010190610b95565b505050509050919050565b5f5f9054906101000a900473ffffffffffffffffffffffffffffffffffffffff1681565b5f604051905090565b5f5ffd5b5f5ffd5b5f819050919050565b610e2f81610e1d565b8114610e39575f5ffd5b50565b5f81359050610e4a81610e26565b92915050565b5f60208284031215610e6557610e64610e15565b5b5f610e7284828501610e3c565b91505092915050565b5f81519050919050565b5f82825260208201905092915050565b5f819050602082019050919050565b610ead81610e1d565b82525050565b5f81519050919050565b5f82825260208201905092915050565b8281835e5f83830152505050565b5f601f19601f8301169050919050565b5f610ef582610eb3565b610eff8185610ebd565b9350610f0f818560208601610ecd565b610f1881610edb565b840191505092915050565b5f73ffffffffffffffffffffffffffffffffffffffff82169050919050565b5f610f4c82610f23565b9050919050565b610f5c81610f42565b82525050565b5f60a083015f830151610f775f860182610ea4565b5060208301518482036020860152610f8f8282610eeb565b91505060408301518482036040860152610fa98282610eeb565b9150506060830151610fbe6060860182610ea4565b506080830151610fd16080860182610f53565b508091505092915050565b5f610fe78383610f62565b905092915050565b5f602082019050919050565b5f61100582610e7b565b61100f8185610e85565b93508360208202850161102185610e95565b805f5b8581101561105c578484038952815161103d8582610fdc565b945061104883610fef565b925060208a01995050600181019050611024565b50829750879550505050505092915050565b5f6020820190508181035f8301526110868184610ffb565b905092915050565b5f5ffd5b5f5ffd5b7f4e487b71000000000000000000000000000000000000000000000000000000005f52604160045260245ffd5b6110cc82610edb565b810181811067ffffffffffffffff821117156110eb576110ea611096565b5b80604052505050565b5f6110fd610e0c565b905061110982826110c3565b919050565b5f67ffffffffffffffff82111561112857611127611096565b5b61113182610edb565b9050602081019050919050565b828183375f83830152505050565b5f61115e6111598461110e565b6110f4565b90508281526020810184848401111561117a57611179611092565b5b61118584828561113e565b509392505050565b5f82601f8301126111a1576111a061108e565b5b81356111b184826020860161114c565b91505092915050565b5f5f5f5f608085870312156111d2576111d1610e15565b5b5f6111df87828801610e3c565b945050602085013567ffffffffffffffff811115611200576111ff610e19565b5b61120c8782880161118d565b935050604085013567ffffffffffffffff81111561122d5761122c610e19565b5b6112398782880161118d565b925050606085013567ffffffffffffffff81111561125a57611259610e19565b5b6112668782880161118d565b91505092959194509250565b5f8115159050919050565b61128681611272565b82525050565b5f60208201905061129f5f83018461127d565b92915050565b5f5f5f606084860312156112bc576112bb610e15565b5b5f6112c986828701610e3c565b935050602084013567ffffffffffffffff8111156112ea576112e9610e19565b5b6112f68682870161118d565b925050604084013567ffffffffffffffff81111561131757611316610e19565b5b6113238682870161118d565b9150509250925092565b61133681610e1d565b82525050565b5f60208201905061134f5f83018461132d565b92915050565b5f81519050919050565b5f82825260208201905092915050565b5f819050602082019050919050565b5f60c083015f8301516113935f860182610ea4565b50602083015184820360208601526113ab8282610eeb565b915050604083015184820360408601526113c58282610eeb565b915050606083015184820360608601526113df8282610eeb565b91505060808301516113f46080860182610ea4565b5060a083015161140760a0860182610f53565b508091505092915050565b5f61141d838361137e565b905092915050565b5f602082019050919050565b5f61143b82611355565b611445818561135f565b9350836020820285016114578561136f565b805f5b8581101561149257848403895281516114738582611412565b945061147e83611425565b925060208a0199505060018101905061145a565b50829750879550505050505092915050565b5f6020820190508181035f8301526114bc8184611431565b905092915050565b6114cd81610f42565b82525050565b5f6020820190506114e65f8301846114c4565b92915050565b7f4e487b71000000000000000000000000000000000000000000000000000000005f52602260045260245ffd5b5f600282049050600182168061153057607f821691505b602082108103611543576115426114ec565b5b50919050565b5f82825260208201905092915050565b7f496e76616c69642073747564656e7449640000000000000000000000000000005f82015250565b5f61158d601183611549565b915061159882611559565b602082019050919050565b5f6020820190508181035f8301526115ba81611581565b9050919050565b7f646f63756d656e745479706520726571756972656400000000000000000000005f82015250565b5f6115f5601583611549565b9150611600826115c1565b602082019050919050565b5f6020820190508181035f830152611622816115e9565b9050919050565b7f646f63756d656e744861736820726571756972656400000000000000000000005f82015250565b5f61165d601583611549565b915061166882611629565b602082019050919050565b5f6020820190508181035f83015261168a81611651565b9050919050565b5f819050815f5260205f209050919050565b5f6020601f8301049050919050565b5f82821b905092915050565b5f600883026116ed7fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff826116b2565b6116f786836116b2565b95508019841693508086168417925050509392505050565b5f819050919050565b5f61173261172d61172884610e1d565b61170f565b610e1d565b9050919050565b5f819050919050565b61174b83611718565b61175f61175782611739565b8484546116be565b825550505050565b5f5f905090565b611776611767565b611781818484611742565b505050565b5f5b828110156117a75761179c5f82840161176e565b600181019050611788565b505050565b601f8211156117fa57828211156117f9576117c681611691565b6117cf836116a3565b6117d8856116a3565b60208610156117e5575f90505b8083016117f482840382611786565b505050505b5b505050565b5f82821c905092915050565b5f61181a5f19846008026117ff565b1980831691505092915050565b5f611832838361180b565b9150826002028217905092915050565b61184b82610eb3565b67ffffffffffffffff81111561186457611863611096565b5b61186e8254611519565b6118798282856117ac565b5f60209050601f8311600181146118aa575f8415611898578287015190505b6118a28582611827565b865550611909565b601f1984166118b886611691565b5f5b828110156118df578489015182556001820191506020850194506020810190506118ba565b868310156118fc57848901516118f8601f89168261180b565b8355505b6001600288020188555050505b505050505050565b5f61191b82610eb3565b6119258185611549565b9350611935818560208601610ecd565b61193e81610edb565b840191505092915050565b5f6080820190508181035f8301526119618187611911565b905081810360208301526119758186611911565b905081810360408301526119898185611911565b9050611998606083018461132d565b95945050505050565b7f496e76616c6964206170706c69636174696f6e496400000000000000000000005f82015250565b5f6119d5601583611549565b91506119e0826119a1565b602082019050919050565b5f6020820190508181035f830152611a02816119c9565b9050919050565b7f6576656e745479706520726571756972656400000000000000000000000000005f82015250565b5f611a3d601283611549565b9150611a4882611a09565b602082019050919050565b5f6020820190508181035f830152611a6a81611a31565b9050919050565b5f6060820190508181035f830152611a898186611911565b90508181036020830152611a9d8185611911565b9050611aac604083018461132d565b949350505050565b7f4e487b71000000000000000000000000000000000000000000000000000000005f52603260045260245ffdfea26469706673582212207e2ecf35c1391a05645db24abc9919382c4c60cd61381ed6bbd22ad18252c86364736f6c63430008220033\r\n";

    private static String librariesLinkedBinary;

    public static final String FUNC_ADMIN = "admin";

    public static final String FUNC_GETDOCUMENTRECORDCOUNT = "getDocumentRecordCount";

    public static final String FUNC_GETDOCUMENTRECORDS = "getDocumentRecords";

    public static final String FUNC_GETRECRUITMENTEVENTCOUNT = "getRecruitmentEventCount";

    public static final String FUNC_GETRECRUITMENTEVENTS = "getRecruitmentEvents";

    public static final String FUNC_RECORDDOCUMENTHASH = "recordDocumentHash";

    public static final String FUNC_RECORDRECRUITMENTEVENT = "recordRecruitmentEvent";

    public static final String FUNC_VERIFYDOCUMENT = "verifyDocument";

    public static final Event DOCUMENTHASHRECORDED_EVENT = new Event("DocumentHashRecorded", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}, new TypeReference<Address>(true) {}));
    ;

    public static final Event RECRUITMENTEVENTRECORDED_EVENT = new Event("RecruitmentEventRecorded", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}, new TypeReference<Address>(true) {}));
    ;

    @Deprecated
    protected BlockHire(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected BlockHire(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected BlockHire(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected BlockHire(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static List<DocumentHashRecordedEventResponse> getDocumentHashRecordedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(DOCUMENTHASHRECORDED_EVENT, transactionReceipt);
        ArrayList<DocumentHashRecordedEventResponse> responses = new ArrayList<DocumentHashRecordedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            DocumentHashRecordedEventResponse typedResponse = new DocumentHashRecordedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.studentId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.recordedBy = (String) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.documentType = (String) eventValues.getNonIndexedValues().get(0).getValue();
            typedResponse.documentHash = (String) eventValues.getNonIndexedValues().get(1).getValue();
            typedResponse.ipfsCid = (String) eventValues.getNonIndexedValues().get(2).getValue();
            typedResponse.timestamp = (BigInteger) eventValues.getNonIndexedValues().get(3).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static DocumentHashRecordedEventResponse getDocumentHashRecordedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(DOCUMENTHASHRECORDED_EVENT, log);
        DocumentHashRecordedEventResponse typedResponse = new DocumentHashRecordedEventResponse();
        typedResponse.log = log;
        typedResponse.studentId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.recordedBy = (String) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.documentType = (String) eventValues.getNonIndexedValues().get(0).getValue();
        typedResponse.documentHash = (String) eventValues.getNonIndexedValues().get(1).getValue();
        typedResponse.ipfsCid = (String) eventValues.getNonIndexedValues().get(2).getValue();
        typedResponse.timestamp = (BigInteger) eventValues.getNonIndexedValues().get(3).getValue();
        return typedResponse;
    }

    public Flowable<DocumentHashRecordedEventResponse> documentHashRecordedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getDocumentHashRecordedEventFromLog(log));
    }

    public Flowable<DocumentHashRecordedEventResponse> documentHashRecordedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(DOCUMENTHASHRECORDED_EVENT));
        return documentHashRecordedEventFlowable(filter);
    }

    public static List<RecruitmentEventRecordedEventResponse> getRecruitmentEventRecordedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(RECRUITMENTEVENTRECORDED_EVENT, transactionReceipt);
        ArrayList<RecruitmentEventRecordedEventResponse> responses = new ArrayList<RecruitmentEventRecordedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            RecruitmentEventRecordedEventResponse typedResponse = new RecruitmentEventRecordedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.applicationId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.recordedBy = (String) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.eventType = (String) eventValues.getNonIndexedValues().get(0).getValue();
            typedResponse.eventData = (String) eventValues.getNonIndexedValues().get(1).getValue();
            typedResponse.timestamp = (BigInteger) eventValues.getNonIndexedValues().get(2).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static RecruitmentEventRecordedEventResponse getRecruitmentEventRecordedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(RECRUITMENTEVENTRECORDED_EVENT, log);
        RecruitmentEventRecordedEventResponse typedResponse = new RecruitmentEventRecordedEventResponse();
        typedResponse.log = log;
        typedResponse.applicationId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.recordedBy = (String) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.eventType = (String) eventValues.getNonIndexedValues().get(0).getValue();
        typedResponse.eventData = (String) eventValues.getNonIndexedValues().get(1).getValue();
        typedResponse.timestamp = (BigInteger) eventValues.getNonIndexedValues().get(2).getValue();
        return typedResponse;
    }

    public Flowable<RecruitmentEventRecordedEventResponse> recruitmentEventRecordedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getRecruitmentEventRecordedEventFromLog(log));
    }

    public Flowable<RecruitmentEventRecordedEventResponse> recruitmentEventRecordedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(RECRUITMENTEVENTRECORDED_EVENT));
        return recruitmentEventRecordedEventFlowable(filter);
    }

    public RemoteFunctionCall<String> admin() {
        final Function function = new Function(FUNC_ADMIN, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<BigInteger> getDocumentRecordCount(BigInteger studentId) {
        final Function function = new Function(FUNC_GETDOCUMENTRECORDCOUNT, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(studentId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<List> getDocumentRecords(BigInteger studentId) {
        final Function function = new Function(FUNC_GETDOCUMENTRECORDS, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(studentId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<DynamicArray<DocumentRecord>>() {}));
        return new RemoteFunctionCall<List>(function,
                new Callable<List>() {
                    @Override
                    @SuppressWarnings("unchecked")
                    public List call() throws Exception {
                        List<Type> result = (List<Type>) executeCallSingleValueReturn(function, List.class);
                        return convertToNative(result);
                    }
                });
    }

    public RemoteFunctionCall<BigInteger> getRecruitmentEventCount(BigInteger applicationId) {
        final Function function = new Function(FUNC_GETRECRUITMENTEVENTCOUNT, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(applicationId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<List> getRecruitmentEvents(BigInteger applicationId) {
        final Function function = new Function(FUNC_GETRECRUITMENTEVENTS, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(applicationId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<DynamicArray<RecruitmentEvent>>() {}));
        return new RemoteFunctionCall<List>(function,
                new Callable<List>() {
                    @Override
                    @SuppressWarnings("unchecked")
                    public List call() throws Exception {
                        List<Type> result = (List<Type>) executeCallSingleValueReturn(function, List.class);
                        return convertToNative(result);
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> recordDocumentHash(BigInteger studentId, String documentType, String documentHash, String ipfsCid) {
        final Function function = new Function(
                FUNC_RECORDDOCUMENTHASH, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(studentId), 
                new org.web3j.abi.datatypes.Utf8String(documentType), 
                new org.web3j.abi.datatypes.Utf8String(documentHash), 
                new org.web3j.abi.datatypes.Utf8String(ipfsCid)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> recordRecruitmentEvent(BigInteger applicationId, String eventType, String eventData) {
        final Function function = new Function(
                FUNC_RECORDRECRUITMENTEVENT, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(applicationId), 
                new org.web3j.abi.datatypes.Utf8String(eventType), 
                new org.web3j.abi.datatypes.Utf8String(eventData)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Boolean> verifyDocument(BigInteger studentId, String documentType, String documentHash) {
        final Function function = new Function(FUNC_VERIFYDOCUMENT, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(studentId), 
                new org.web3j.abi.datatypes.Utf8String(documentType), 
                new org.web3j.abi.datatypes.Utf8String(documentHash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    @Deprecated
    public static BlockHire load(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return new BlockHire(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static BlockHire load(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new BlockHire(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static BlockHire load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new BlockHire(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static BlockHire load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new BlockHire(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<BlockHire> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(BlockHire.class, web3j, credentials, contractGasProvider, getDeploymentBinary(), "");
    }

    public static RemoteCall<BlockHire> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(BlockHire.class, web3j, transactionManager, contractGasProvider, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<BlockHire> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(BlockHire.class, web3j, credentials, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<BlockHire> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(BlockHire.class, web3j, transactionManager, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    public static void linkLibraries(List<Contract.LinkReference> references) {
        librariesLinkedBinary = linkBinaryWithReferences(BINARY, references);
    }

    private static String getDeploymentBinary() {
        if (librariesLinkedBinary != null) {
            return librariesLinkedBinary;
        } else {
            return BINARY;
        }
    }

    public static class DocumentRecord extends DynamicStruct {
        public BigInteger studentId;

        public String documentType;

        public String documentHash;

        public String ipfsCid;

        public BigInteger timestamp;

        public String recordedBy;

        public DocumentRecord(BigInteger studentId, String documentType, String documentHash, String ipfsCid, BigInteger timestamp, String recordedBy) {
            super(new org.web3j.abi.datatypes.generated.Uint256(studentId), 
                    new org.web3j.abi.datatypes.Utf8String(documentType), 
                    new org.web3j.abi.datatypes.Utf8String(documentHash), 
                    new org.web3j.abi.datatypes.Utf8String(ipfsCid), 
                    new org.web3j.abi.datatypes.generated.Uint256(timestamp), 
                    new org.web3j.abi.datatypes.Address(160, recordedBy));
            this.studentId = studentId;
            this.documentType = documentType;
            this.documentHash = documentHash;
            this.ipfsCid = ipfsCid;
            this.timestamp = timestamp;
            this.recordedBy = recordedBy;
        }

        public DocumentRecord(Uint256 studentId, Utf8String documentType, Utf8String documentHash, Utf8String ipfsCid, Uint256 timestamp, Address recordedBy) {
            super(studentId, documentType, documentHash, ipfsCid, timestamp, recordedBy);
            this.studentId = studentId.getValue();
            this.documentType = documentType.getValue();
            this.documentHash = documentHash.getValue();
            this.ipfsCid = ipfsCid.getValue();
            this.timestamp = timestamp.getValue();
            this.recordedBy = recordedBy.getValue();
        }
    }

    public static class RecruitmentEvent extends DynamicStruct {
        public BigInteger applicationId;

        public String eventType;

        public String eventData;

        public BigInteger timestamp;

        public String recordedBy;

        public RecruitmentEvent(BigInteger applicationId, String eventType, String eventData, BigInteger timestamp, String recordedBy) {
            super(new org.web3j.abi.datatypes.generated.Uint256(applicationId), 
                    new org.web3j.abi.datatypes.Utf8String(eventType), 
                    new org.web3j.abi.datatypes.Utf8String(eventData), 
                    new org.web3j.abi.datatypes.generated.Uint256(timestamp), 
                    new org.web3j.abi.datatypes.Address(160, recordedBy));
            this.applicationId = applicationId;
            this.eventType = eventType;
            this.eventData = eventData;
            this.timestamp = timestamp;
            this.recordedBy = recordedBy;
        }

        public RecruitmentEvent(Uint256 applicationId, Utf8String eventType, Utf8String eventData, Uint256 timestamp, Address recordedBy) {
            super(applicationId, eventType, eventData, timestamp, recordedBy);
            this.applicationId = applicationId.getValue();
            this.eventType = eventType.getValue();
            this.eventData = eventData.getValue();
            this.timestamp = timestamp.getValue();
            this.recordedBy = recordedBy.getValue();
        }
    }

    public static class DocumentHashRecordedEventResponse extends BaseEventResponse {
        public BigInteger studentId;

        public String recordedBy;

        public String documentType;

        public String documentHash;

        public String ipfsCid;

        public BigInteger timestamp;
    }

    public static class RecruitmentEventRecordedEventResponse extends BaseEventResponse {
        public BigInteger applicationId;

        public String recordedBy;

        public String eventType;

        public String eventData;

        public BigInteger timestamp;
    }
}
